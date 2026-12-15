using System;
using System.Collections.Generic;
using System.Diagnostics;
using System.IO;
using System.ServiceProcess;
using System.Text;
using System.Threading;

namespace EzScrumServiceWrapper
{
    public class EzScrumWindowsService : ServiceBase
    {
        private readonly string _appDir;
        private Process _javaProcess;
        private StreamWriter _stdoutWriter;
        private StreamWriter _stderrWriter;
        private readonly object _logLock = new object();
        private volatile bool _stopping = false;

        public EzScrumWindowsService(string serviceName)
        {
            _appDir = AppDomain.CurrentDomain.BaseDirectory.TrimEnd('\\', '/');
            ServiceName = string.IsNullOrWhiteSpace(serviceName) ? "ezScrum" : serviceName.Trim();
            CanStop = true;
            CanShutdown = true;
            AutoLog = true;
        }

        public static int Main(string[] args)
        {
            string serviceName = ResolveServiceName(args);
            bool consoleMode = false;
            if (args != null)
            {
                foreach (string a in args)
                {
                    if (string.Equals(a, "--console", StringComparison.OrdinalIgnoreCase))
                    {
                        consoleMode = true;
                    }
                }
            }

            EzScrumWindowsService service = new EzScrumWindowsService(serviceName);
            if (consoleMode || Environment.UserInteractive)
            {
                Console.WriteLine("Running ezScrum service wrapper in console mode (ServiceName=" + service.ServiceName + ")...");
                Console.WriteLine("Press Ctrl+C to stop.");
                ManualResetEvent exitEvent = new ManualResetEvent(false);
                Console.CancelKeyPress += (s, e) =>
                {
                    e.Cancel = true;
                    exitEvent.Set();
                };
                try
                {
                    service.StartJavaProcess();
                    exitEvent.WaitOne();
                }
                finally
                {
                    service.StopJavaProcess();
                }
                return 0;
            }

            ServiceBase.Run(service);
            return 0;
        }

        private static string ResolveServiceName(string[] args)
        {
            if (args != null)
            {
                for (int i = 0; i < args.Length - 1; i++)
                {
                    if (string.Equals(args[i], "--service-name", StringComparison.OrdinalIgnoreCase))
                    {
                        string val = args[i + 1];
                        if (!string.IsNullOrWhiteSpace(val))
                        {
                            return val.Trim();
                        }
                    }
                }
            }

            try
            {
                string appDir = AppDomain.CurrentDomain.BaseDirectory.TrimEnd('\\', '/');
                Dictionary<string, string> cfg = LoadServerConf(Path.Combine(appDir, "server.conf"));
                string configured;
                if (cfg.TryGetValue("SERVICE_NAME", out configured) && !string.IsNullOrWhiteSpace(configured))
                {
                    return configured.Trim();
                }
            }
            catch
            {
                // Fall back to default service name
            }

            return "ezScrum";
        }

        private static Dictionary<string, string> LoadServerConf(string path)
        {
            Dictionary<string, string> map = new Dictionary<string, string>(StringComparer.OrdinalIgnoreCase);
            if (!File.Exists(path))
            {
                return map;
            }

            foreach (string rawLine in File.ReadAllLines(path, Encoding.UTF8))
            {
                string line = rawLine.Trim();
                if (line.Length == 0 || line.StartsWith("#"))
                {
                    continue;
                }
                int idx = line.IndexOf('=');
                if (idx > 0)
                {
                    string key = line.Substring(0, idx).Trim();
                    string val = line.Substring(idx + 1).Trim();
                    map[key] = val;
                }
            }
            return map;
        }

        protected override void OnStart(string[] args)
        {
            _stopping = false;
            StartJavaProcess();
        }

        protected override void OnStop()
        {
            StopJavaProcess();
        }

        protected override void OnShutdown()
        {
            StopJavaProcess();
        }

        private void StartJavaProcess()
        {
            string iniPath = Path.Combine(_appDir, "ezScrum.ini");
            string confPath = Path.Combine(_appDir, "server.conf");
            if (!File.Exists(iniPath))
            {
                throw new FileNotFoundException("ezScrum.ini not found. Run setup.bat first.", iniPath);
            }
            if (!File.Exists(confPath))
            {
                throw new FileNotFoundException("server.conf not found. Run setup.bat first.", confPath);
            }

            Dictionary<string, string> cfg = LoadServerConf(confPath);
            string jettyHost = GetOrDefault(cfg, "JETTY_HOST", "0.0.0.0");
            string jettyPort = GetOrDefault(cfg, "JETTY_PORT", "8080");
            string javaHome = GetOrDefault(cfg, "JAVA_HOME", Environment.GetEnvironmentVariable("JAVA_HOME") ?? "");
            string jvmOpts = GetOrDefault(cfg, "JVM_OPTS", "-Xms256m -Xmx1024m");

            string javaExe = Path.Combine(javaHome, "bin", "java.exe");
            if (string.IsNullOrWhiteSpace(javaHome) || !File.Exists(javaExe))
            {
                throw new FileNotFoundException("java.exe not found at '" + javaExe + "'. Check JAVA_HOME in server.conf.");
            }

            string cp = @"start.jar;lib\*;lib\Jetty\*;lib\tomcat5.5\*;WebContent\WEB-INF\lib\ant.jar;WebContent\WEB-INF\lib\ant-launcher.jar";
            string toolsJar = Path.Combine(javaHome, "lib", "tools.jar");
            if (File.Exists(toolsJar))
            {
                cp += ";" + toolsJar;
            }

            string logsDir = Path.Combine(_appDir, "logs");
            Directory.CreateDirectory(logsDir);

            lock (_logLock)
            {
                _stdoutWriter = new StreamWriter(Path.Combine(logsDir, "service-stdout.log"), true, Encoding.UTF8) { AutoFlush = true };
                _stderrWriter = new StreamWriter(Path.Combine(logsDir, "service-stderr.log"), true, Encoding.UTF8) { AutoFlush = true };
                string banner = string.Format("[{0:yyyy-MM-dd HH:mm:ss}] === Starting ezScrum Service ({1}) on http://{2}:{3}/ezScrum ===",
                    DateTime.Now, ServiceName, jettyHost, jettyPort);
                _stdoutWriter.WriteLine(banner);
                _stderrWriter.WriteLine(banner);
            }

            string arguments = string.Format("{0} -Djetty.host={1} -Djetty.port={2} -cp \"{3}\" ntut.csie.ezScrum.web.JettyServer",
                jvmOpts, jettyHost, jettyPort, cp);

            ProcessStartInfo psi = new ProcessStartInfo
            {
                FileName = javaExe,
                Arguments = arguments,
                WorkingDirectory = _appDir,
                UseShellExecute = false,
                CreateNoWindow = true,
                RedirectStandardOutput = true,
                RedirectStandardError = true
            };
            psi.EnvironmentVariables["JAVA_HOME"] = javaHome;

            Process proc = new Process { StartInfo = psi, EnableRaisingEvents = true };
            proc.OutputDataReceived += (s, e) =>
            {
                if (e.Data != null)
                {
                    WriteLog(_stdoutWriter, e.Data);
                }
            };
            proc.ErrorDataReceived += (s, e) =>
            {
                if (e.Data != null)
                {
                    WriteLog(_stderrWriter, e.Data);
                }
            };
            proc.Exited += (s, e) =>
            {
                int exitCode = 0;
                try { exitCode = proc.ExitCode; } catch { }
                WriteLog(_stderrWriter, string.Format("[{0:yyyy-MM-dd HH:mm:ss}] ezScrum Java process exited (code={1}).", DateTime.Now, exitCode));
                RemovePidFile();
                if (!_stopping && !Environment.UserInteractive)
                {
                    ExitCode = (exitCode != 0) ? exitCode : 1;
                    try { Stop(); } catch { }
                }
            };

            if (!proc.Start())
            {
                throw new InvalidOperationException("Failed to start Java process: " + javaExe);
            }

            _javaProcess = proc;
            proc.BeginOutputReadLine();
            proc.BeginErrorReadLine();

            try
            {
                File.WriteAllText(Path.Combine(_appDir, "ezscrum.pid"), proc.Id.ToString(), new UTF8Encoding(false));
            }
            catch { }

            // Brief sanity wait to detect immediate JVM launch failures
            if (proc.WaitForExit(1500))
            {
                int code = proc.ExitCode;
                CloseLogWriters();
                RemovePidFile();
                throw new InvalidOperationException("ezScrum Java process terminated immediately with exit code " + code + ". Check logs\\service-stderr.log.");
            }
        }

        private void StopJavaProcess()
        {
            _stopping = true;
            Process proc = _javaProcess;
            _javaProcess = null;

            if (proc != null)
            {
                try
                {
                    if (!proc.HasExited)
                    {
                        WriteLog(_stdoutWriter, string.Format("[{0:yyyy-MM-dd HH:mm:ss}] === Stopping ezScrum Service ({1}, PID {2}) ===",
                            DateTime.Now, ServiceName, proc.Id));

                        // Terminate the Java process tree cleanly so no child processes remain
                        try
                        {
                            ProcessStartInfo killPsi = new ProcessStartInfo
                            {
                                FileName = "taskkill.exe",
                                Arguments = "/PID " + proc.Id + " /T /F",
                                UseShellExecute = false,
                                CreateNoWindow = true
                            };
                            using (Process killer = Process.Start(killPsi))
                            {
                                if (killer != null)
                                {
                                    killer.WaitForExit(8000);
                                }
                            }
                        }
                        catch
                        {
                            try { proc.Kill(); } catch { }
                        }

                        proc.WaitForExit(5000);
                    }
                }
                catch { }
                finally
                {
                    try { proc.Dispose(); } catch { }
                }
            }

            RemovePidFile();
            CloseLogWriters();
        }

        private void WriteLog(StreamWriter writer, string line)
        {
            lock (_logLock)
            {
                if (writer != null)
                {
                    try { writer.WriteLine(line); } catch { }
                }
            }
        }

        private void CloseLogWriters()
        {
            lock (_logLock)
            {
                if (_stdoutWriter != null)
                {
                    try { _stdoutWriter.Flush(); _stdoutWriter.Dispose(); } catch { }
                    _stdoutWriter = null;
                }
                if (_stderrWriter != null)
                {
                    try { _stderrWriter.Flush(); _stderrWriter.Dispose(); } catch { }
                    _stderrWriter = null;
                }
            }
        }

        private void RemovePidFile()
        {
            try
            {
                string pidFile = Path.Combine(_appDir, "ezscrum.pid");
                if (File.Exists(pidFile))
                {
                    File.Delete(pidFile);
                }
            }
            catch { }
        }

        private static string GetOrDefault(Dictionary<string, string> cfg, string key, string fallback)
        {
            string val;
            if (cfg.TryGetValue(key, out val) && !string.IsNullOrWhiteSpace(val))
            {
                return val.Trim();
            }
            return fallback;
        }
    }
}
