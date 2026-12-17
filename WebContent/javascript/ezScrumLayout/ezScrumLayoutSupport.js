Ext.ns('ezScrum.layout');

// 將 window 的設定固定大小、屬性、狀態
// 暫時只想到這些，其他有用的再自行加入
ezScrum.layout.Window = Ext.extend(Ext.Window, {
	width       	: 700,
    modal       	: true,
    closeAction 	: 'hide',		// 當按下關閉時隱藏
    constrain		: true,			// 限制視窗不能超出目前頁面
    resizable		: true,
    frame			: true
});


// 將 TaskBoard 移動時會跳出的視窗內的 Form 設定屬性
ezScrum.layout.TaskBoardCardWindowForm = Ext.extend(Ext.form.FormPanel, {
	bodyStyle     : 'padding:15px',
    defaultType   : 'textfield',
    labelAlign    : 'right',
    labelWidth    : 100,
    border        : false,
    monitorValid  : true,
    defaults      : {
    	width: 500,
        msgTarget : 'side'
    }
});


// 顯示資料用的 Form
ezScrum.layout.InfoForm = Ext.extend(Ext.form.FormPanel, {
	bodyStyle     : 'padding:5px',
    defaultType   : 'textfield',
    labelAlign    : 'right',
    labelWidth    : 150,
    border        : false,
    frame		  : true
});


// HTML5 SVG Burndown Chart (replaces obsolete ExtJS 3 Flash linechart)
ezScrum.BurndownSvgChart = Ext.extend(Ext.BoxComponent, {
	xField: 'Date',
	autoEl: {
		tag: 'div',
		style: 'position:relative;width:100%;height:100%;background:#ffffff;overflow:hidden;'
	},
	initComponent: function() {
		ezScrum.BurndownSvgChart.superclass.initComponent.apply(this, arguments);
		this._onStoreChanged = this.renderChart.createDelegate(this);
		if (this.store) {
			this.store.on('load', this._onStoreChanged);
			this.store.on('datachanged', this._onStoreChanged);
			this.store.on('clear', this._onStoreChanged);
		}
	},
	afterRender: function() {
		ezScrum.BurndownSvgChart.superclass.afterRender.apply(this, arguments);
		this._onWindowResize = this.renderChart.createDelegate(this);
		Ext.EventManager.onWindowResize(this._onWindowResize, this);
		this._lastRenderW = 0;
		this._lastRenderH = 0;
		if (typeof ResizeObserver !== 'undefined' && this.el && this.el.dom) {
			var self = this;
			this._resizeObserver = new ResizeObserver(function() {
				if (!self.rendered || !self.el || !self.el.dom) {
					return;
				}
				var cw = self.el.dom.clientWidth;
				var ch = self.el.dom.clientHeight;
				if (cw > 0 && ch > 0 && (cw !== self._lastRenderW || ch !== self._lastRenderH)) {
					self.renderChart();
				}
			});
			this._resizeObserver.observe(this.el.dom);
		}
		this.renderChart();
		this.renderChart.defer(80, this);
	},
	onResize: function(adjWidth, adjHeight, rawWidth, rawHeight) {
		ezScrum.BurndownSvgChart.superclass.onResize.apply(this, arguments);
		this.renderChart();
	},
	beforeDestroy: function() {
		if (this._resizeObserver) {
			try {
				this._resizeObserver.disconnect();
			} catch (e) {}
			this._resizeObserver = null;
		}
		if (this._onWindowResize) {
			Ext.EventManager.removeResizeListener(this._onWindowResize, this);
		}
		if (this.store && this._onStoreChanged) {
			this.store.un('load', this._onStoreChanged);
			this.store.un('datachanged', this._onStoreChanged);
			this.store.un('clear', this._onStoreChanged);
		}
		ezScrum.BurndownSvgChart.superclass.beforeDestroy.apply(this, arguments);
	},
	parseNumeric: function(val) {
		if (val === null || val === undefined || val === '' || val === 'null') {
			return null;
		}
		var n = Number(val);
		return (!isNaN(n) && isFinite(n)) ? n : null;
	},
	formatNumber: function(val) {
		if (val === null || val === undefined) {
			return '-';
		}
		var rounded = Math.round(val * 100) / 100;
		if (rounded === 0) {
			return '0';
		}
		return String(rounded);
	},
	formatAxisDate: function(dateStr) {
		var s = String(dateStr || '');
		var m = s.match(/^\d{4}[\/\-](\d{1,2}[\/\-]\d{1,2})$/);
		return m ? m[1] : s;
	},
	escapeHtml: function(str) {
		return String(str || '')
			.replace(/&/g, '&amp;')
			.replace(/</g, '&lt;')
			.replace(/>/g, '&gt;')
			.replace(/"/g, '&quot;');
	},
	computeNiceStep: function(maxVal, targetTicks) {
		var rough = maxVal / Math.max(targetTicks, 1);
		var pow10 = Math.pow(10, Math.floor(Math.log(rough) / Math.LN10));
		var norm = rough / pow10;
		var step;
		if (norm <= 1) {
			step = 1;
		} else if (norm <= 2) {
			step = 2;
		} else if (norm <= 5) {
			step = 5;
		} else {
			step = 10;
		}
		return step * pow10;
	},
	renderChart: function() {
		if (!this.rendered || !this.el || !this.el.dom) {
			return;
		}
		var container = this.el.dom;
		var width = container.clientWidth || (this.ownerCt && this.ownerCt.body ? this.ownerCt.body.getWidth(true) : 0) || 460;
		var height = container.clientHeight || (this.ownerCt && this.ownerCt.body ? this.ownerCt.body.getHeight(true) : 0) || 260;
		this._lastRenderW = container.clientWidth || 0;
		this._lastRenderH = container.clientHeight || 0;
		if (width < 120) { width = 460; }
		if (height < 120) { height = 260; }

		var records = this.store ? this.store.getRange() : [];
		if (!records || records.length === 0) {
			container.innerHTML = '<div style="display:flex;align-items:center;justify-content:center;width:100%;height:100%;color:#888;font:12px Arial,sans-serif;">No data to display</div>';
			return;
		}

		var seriesCfg = this.series || [
			{ displayName: 'Ideal Point', yField: 'IdealPoint', style: { color: '#5b9bd5' } },
			{ displayName: 'Real Point', yField: 'RealPoint', style: { color: '#FF0000' } }
		];
		var xField = this.xField || 'Date';

		var dates = [];
		var seriesData = [];
		var maxVal = 0;
		for (var sIdx = 0; sIdx < seriesCfg.length; sIdx++) {
			seriesData.push([]);
		}
		for (var i = 0; i < records.length; i++) {
			var rec = records[i];
			dates.push(rec.get(xField));
			for (var s = 0; s < seriesCfg.length; s++) {
				var v = this.parseNumeric(rec.get(seriesCfg[s].yField));
				seriesData[s].push(v);
				if (v !== null && v > maxVal) {
					maxVal = v;
				}
			}
		}

		if (maxVal <= 0) {
			maxVal = 5;
		}
		var yStep = this.computeNiceStep(maxVal, 5);
		var yMax = Math.ceil(maxVal / yStep) * yStep;
		if (yMax <= 0) {
			yMax = 5;
			yStep = 1;
		}

		var padTop = 28;
		var padRight = 18;
		var padBottom = 42;
		var padLeft = 44;
		var plotW = Math.max(width - padLeft - padRight, 40);
		var plotH = Math.max(height - padTop - padBottom, 40);
		var count = dates.length;
		var xPos = function(idx) {
			if (count <= 1) {
				return padLeft + plotW / 2;
			}
			return padLeft + (plotW * idx) / (count - 1);
		};
		var yPos = function(val) {
			return padTop + plotH - (plotH * val) / yMax;
		};

		var svg = [];
		svg.push('<svg xmlns="http://www.w3.org/2000/svg" width="' + width + '" height="' + height + '" viewBox="0 0 ' + width + ' ' + height + '" style="display:block;font-family:Arial,Helvetica,sans-serif;user-select:none;">');
		svg.push('<rect x="' + padLeft + '" y="' + padTop + '" width="' + plotW + '" height="' + plotH + '" fill="#fcfdff" stroke="#d8e0ea" stroke-width="1"/>');

		// Y-axis gridlines and ticks
		var tickCount = Math.round(yMax / yStep);
		for (var t = 0; t <= tickCount; t++) {
			var yVal = t * yStep;
			var y = yPos(yVal);
			svg.push('<line x1="' + padLeft + '" y1="' + y.toFixed(1) + '" x2="' + (padLeft + plotW) + '" y2="' + y.toFixed(1) + '" stroke="' + (t === 0 ? '#9aa8b8' : '#e6ecf2') + '" stroke-width="1"/>');
			svg.push('<text x="' + (padLeft - 6) + '" y="' + (y + 4).toFixed(1) + '" text-anchor="end" font-size="11" fill="#555">' + this.escapeHtml(this.formatNumber(yVal)) + '</text>');
		}

		// X-axis labels (auto-skip so labels do not overlap)
		var maxLabels = Math.max(2, Math.floor(plotW / 54));
		var labelStep = Math.max(1, Math.ceil(count / maxLabels));
		for (var xi = 0; xi < count; xi++) {
			var x = xPos(xi);
			if (xi % labelStep === 0 || xi === count - 1) {
				if (xi === count - 1 && count > 1 && (count - 1) % labelStep !== 0 && (xPos(count - 1) - xPos(count - 1 - ((count - 1) % labelStep))) < 38) {
					continue;
				}
				svg.push('<line x1="' + x.toFixed(1) + '" y1="' + (padTop + plotH) + '" x2="' + x.toFixed(1) + '" y2="' + (padTop + plotH + 4) + '" stroke="#9aa8b8" stroke-width="1"/>');
				svg.push('<text x="' + x.toFixed(1) + '" y="' + (padTop + plotH + 17) + '" text-anchor="middle" font-size="10" fill="#555">' + this.escapeHtml(this.formatAxisDate(dates[xi])) + '</text>');
			}
		}

		// Draw each series line and points
		for (var si = 0; si < seriesCfg.length; si++) {
			var color = (seriesCfg[si].style && seriesCfg[si].style.color) ? seriesCfg[si].style.color : (si === 0 ? '#5b9bd5' : '#FF0000');
			var isIdeal = (seriesCfg[si].yField === 'IdealPoint');
			var vals = seriesData[si];
			var segments = [];
			var currentSeg = [];
			for (var pi = 0; pi < vals.length; pi++) {
				if (vals[pi] !== null) {
					currentSeg.push(xPos(pi).toFixed(1) + ',' + yPos(vals[pi]).toFixed(1));
				} else if (currentSeg.length > 0) {
					segments.push(currentSeg);
					currentSeg = [];
				}
			}
			if (currentSeg.length > 0) {
				segments.push(currentSeg);
			}
			for (var sg = 0; sg < segments.length; sg++) {
				if (segments[sg].length >= 2) {
					svg.push('<polyline fill="none" stroke="' + color + '" stroke-width="' + (isIdeal ? '2' : '2.5') + '"' + (isIdeal ? ' stroke-dasharray="5,3"' : '') + ' points="' + segments[sg].join(' ') + '"/>');
				}
			}
			for (var di = 0; di < vals.length; di++) {
				if (vals[di] !== null) {
					svg.push('<circle cx="' + xPos(di).toFixed(1) + '" cy="' + yPos(vals[di]).toFixed(1) + '" r="' + (isIdeal ? '2.8' : '3.5') + '" fill="' + color + '" stroke="#ffffff" stroke-width="1"/>');
				}
			}
		}

		// Legend (top-right)
		var legendX = padLeft + plotW;
		for (var li = seriesCfg.length - 1; li >= 0; li--) {
			var lColor = (seriesCfg[li].style && seriesCfg[li].style.color) ? seriesCfg[li].style.color : '#5b9bd5';
			var lName = seriesCfg[li].displayName || seriesCfg[li].yField;
			var estW = lName.length * 6.5 + 22;
			legendX -= estW;
			svg.push('<line x1="' + legendX.toFixed(1) + '" y1="14" x2="' + (legendX + 14).toFixed(1) + '" y2="14" stroke="' + lColor + '" stroke-width="2.5"/>');
			svg.push('<text x="' + (legendX + 18).toFixed(1) + '" y="18" font-size="11" fill="#333">' + this.escapeHtml(lName) + '</text>');
			legendX -= 8;
		}

		// Hover crosshair & hit zones
		svg.push('<line class="ez-bd-guide" x1="0" y1="' + padTop + '" x2="0" y2="' + (padTop + plotH) + '" stroke="#999" stroke-width="1" stroke-dasharray="3,3" style="display:none;"/>');
		var slotW = count > 1 ? (plotW / (count - 1)) : plotW;
		for (var hi = 0; hi < count; hi++) {
			var hx = xPos(hi) - slotW / 2;
			var hw = slotW;
			if (hx < padLeft) { hw -= (padLeft - hx); hx = padLeft; }
			if (hx + hw > padLeft + plotW) { hw = (padLeft + plotW) - hx; }
			svg.push('<rect class="ez-bd-hit" data-idx="' + hi + '" x="' + hx.toFixed(1) + '" y="' + padTop + '" width="' + Math.max(hw, 4).toFixed(1) + '" height="' + plotH + '" fill="transparent" style="cursor:crosshair;"/>');
		}
		svg.push('</svg>');
		svg.push('<div class="ez-bd-tip" style="display:none;position:absolute;pointer-events:none;background:rgba(30,36,44,0.92);color:#fff;padding:6px 9px;border-radius:4px;font:11px/1.5 Arial,sans-serif;box-shadow:0 2px 6px rgba(0,0,0,0.25);white-space:nowrap;z-index:10;"></div>');

		container.innerHTML = svg.join('');

		// Attach hover interactivity
		var self = this;
		var tipEl = container.querySelector('.ez-bd-tip');
		var guideEl = container.querySelector('.ez-bd-guide');
		var hits = container.querySelectorAll('.ez-bd-hit');
		for (var k = 0; k < hits.length; k++) {
			(function(hitRect) {
				hitRect.onmousemove = function() {
					var idx = parseInt(hitRect.getAttribute('data-idx'), 10);
					var cx = xPos(idx);
					guideEl.setAttribute('x1', cx.toFixed(1));
					guideEl.setAttribute('x2', cx.toFixed(1));
					guideEl.style.display = 'block';

					var lines = ['<b>' + self.escapeHtml(dates[idx]) + '</b>'];
					for (var s = 0; s < seriesCfg.length; s++) {
						var c = (seriesCfg[s].style && seriesCfg[s].style.color) ? seriesCfg[s].style.color : '#5b9bd5';
						var lbl = seriesCfg[s].displayName || seriesCfg[s].yField;
						lines.push('<span style="display:inline-block;width:8px;height:8px;border-radius:50%;background:' + c + ';margin-right:5px;"></span>' + self.escapeHtml(lbl) + ': <b>' + self.escapeHtml(self.formatNumber(seriesData[s][idx])) + '</b>');
					}
					tipEl.innerHTML = lines.join('<br/>');
					tipEl.style.display = 'block';
					var tipW = tipEl.offsetWidth || 130;
					var left = cx + 10;
					if (left + tipW > width - 6) {
						left = Math.max(6, cx - tipW - 10);
					}
					tipEl.style.left = left + 'px';
					tipEl.style.top = (padTop + 6) + 'px';
				};
				hitRect.onmouseleave = function() {
					tipEl.style.display = 'none';
					guideEl.style.display = 'none';
				};
			})(hits[k]);
		}
	}
});
Ext.reg('ezburndownchart', ezScrum.BurndownSvgChart);


// Burndown Chart
ezScrum.layout.Chart = Ext.extend(Ext.Panel, {
    frame		: true,
    border		: true,
    anchor		: '49%, 100%',
    style		: 'float:left;top:0;left:0;margin:10px;',
    layout		: 'fit',
    floating	: false,
    margins		: '5 5 5 5'
});


// 整個大 Panel 的 Load Mask 顯示，for Project Management 所有頁面
function MainLoadMaskShow() {
	var obj = Ext.getCmp('ProjectInfoMainLayout');
	if(obj != undefined){
		var mask = new Ext.LoadMask(obj.getEl(), {msg:"loading info..."});
		mask.show();
	}
}


//整個大 Panel 的 Load Mask 隱藏，for Project Management 所有頁面
function MainLoadMaskHide() {
	var obj = Ext.getCmp('ProjectInfoMainLayout');
	if(obj != undefined){
		var mask = new Ext.LoadMask(obj.getEl(), {msg:"loading info..."});
		mask.hide();
	}
}


//整個大 Panel 的 Load Mask 顯示, for Admin Management 所有頁面
function ManagementMainLoadMaskShow() {
	var obj = Ext.getCmp('ManagementMainLayout');
	
	var mask = new Ext.LoadMask(obj.getEl(), {msg:"loading info..."});
	mask.show();
}


//整個大 Panel 的 Load Mask 隱藏，for Admin Management 所有頁面
function ManagementMainLoadMaskHide() {
	var obj = Ext.getCmp('ManagementMainLayout');
	
	var mask = new Ext.LoadMask(obj.getEl(), {msg:"loading info..."});
	mask.hide();
}


//整個大 Panel 的 Load Mask 顯示, for USer Management 所有頁面
function UserManagementMainLoadMaskShow() {
	var obj = Ext.getCmp('UserManagementMainLayout');
	
	var mask = new Ext.LoadMask(obj.getEl(), {msg:"loading info..."});
	mask.show();
}


//整個大 Panel 的 Load Mask 隱藏，for USer Management 所有頁面
function UserManagementMainLoadMaskHide() {
	var obj = Ext.getCmp('UserManagementMainLayout');
	
	var mask = new Ext.LoadMask(obj.getEl(), {msg:"loading info..."});
	mask.hide();
}


// 處理 Json 特殊字元，轉換成正常顯示給使用者觀看的字元
// 原因是因為後端會處理特殊字元後再丟出來
function replaceJsonSpecialChar(str) {
	if (str === null || str === undefined) {
		return '';
	}
	var replaced_str = String(str).replace(/&lt;/ig, "<");
	replaced_str = replaced_str.replace(/&gt;/ig, ">");
	replaced_str = replaced_str.replace(/&apos;/ig, "'");
	
	replaced_str = replaced_str.replace(/&quot;/ig, "\"");
	replaced_str = replaced_str.replace(/&amp;/ig, "&");
	
	return replaced_str;
}
