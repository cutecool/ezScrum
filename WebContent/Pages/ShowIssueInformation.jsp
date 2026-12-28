<%@ page language="java" contentType="text/html" pageEncoding="UTF-8"%>

<html>
<head>
	<title>ezScrum, Issue detail information</title>
	<link rel="shortcut icon" href="images/scrum_16.png"/>

	<!-- extjs -->
	<link rel="stylesheet" type="text/css" href="css/ext/css/ext-all.css" />
	<script type="text/javascript" src="javascript/ext-base.js"></script>
	<script type="text/javascript" src="javascript/ext-all-debug.js"></script>

	<script type="text/javascript">
		// namespace setting
		Ext.ns('ezScrum');
		Ext.ns('ezScrum.review');
		Ext.ns('ezScrum.window');
	</script>

	<!-- ezScrum -->
	<script type="text/javascript" src="javascript/ezScrumLayout/ezScrumLayoutSupport.js"></script>

	<script type="text/javascript">
		function getTabComponent() {
			return Ext.getCmp('IssueInformationTab');
		}

		function buildIssueIframeHtml(projectName, issueID, issueType) {
			return '<iframe src="viewIssueInfo.do?projectName='
					+ encodeURIComponent(projectName || "")
					+ '&issueID='
					+ encodeURIComponent(issueID || "")
					+ '&issueType='
					+ encodeURIComponent(issueType || "")
					+ '" width="100%" height="100%" style="width:100%;height:100%;border:0;display:block;" frameborder="0" scrolling="auto"></iframe>';
		}

		Ext.onReady(function() {
			Ext.QuickTips.init();

			var m_issueID = "";
			var m_projectID = "";
			var m_issueType = "";
			var search = window.location.search;
			if (search && search.length > 1) {
				var urlJSON = Ext.urlDecode(search.substring(1));
				m_issueID = urlJSON.issueID || "";
				m_projectID = urlJSON.projectName || "";
				m_issueType = urlJSON.issueType || "";
			}

			//the tab
			var IssueInformationTabPanel = new Ext.TabPanel({
				id: 'IssueInformationTab',
				name: 'IssueInformationTab',
				activeTab: 0,
				frame: true,
				defaults: {
					bodyStyle: 'overflow:hidden;'
				},
				items: [
					{
						id: 'Tab_' + m_issueType + '_' + m_issueID,
						html: buildIssueIframeHtml(m_projectID, m_issueID, m_issueType),
						title: (m_issueType ? m_issueType : 'Issue') + ' #' + m_issueID
					}
				],
				addTab: function(projectName, issueID, issueType) {
					var type = issueType || "";
					var tabId = 'Tab_' + type + '_' + issueID;
					var tab = this.getItem(tabId);
					if (tab) {
						tab.show();
					} else {
						this.add({
							id: tabId,
							html: buildIssueIframeHtml(projectName, issueID, type),
							title: (type ? type : 'Issue') + ' #' + issueID,
							closable: true
						}).show();
					}
				}
			});

			new Ext.Viewport({
				layout: 'fit',
				items: [IssueInformationTabPanel]
			});
		});
	</script>
</head>
<body>
</body>
</html>
