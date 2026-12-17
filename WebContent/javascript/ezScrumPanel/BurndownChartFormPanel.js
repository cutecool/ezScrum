Ext.ns('ezScrum');

ezScrum._buildBurndownUrl = function(baseUrl, sprintID, type) {
	var url = baseUrl + '?SprintID=' + encodeURIComponent(sprintID) + '&Type=' + encodeURIComponent(type);
	try {
		var search = (window && window.location && window.location.search) ? window.location.search : '';
		var match = search.match(/[?&]PID=([^&#]+)/);
		if (match && match[1]) {
			url += '&PID=' + match[1];
		}
	} catch (e) {}
	return url;
};

ezScrum._loadBurndownStore = function(chartPanel, store, type, attempt) {
	var retryCount = attempt || 0;
	if (retryCount === 0) {
		chartPanel._loadSeq = (chartPanel._loadSeq || 0) + 1;
	}
	var seq = chartPanel._loadSeq;
	Ext.Ajax.request({
		url : ezScrum._buildBurndownUrl(chartPanel.url, chartPanel.sprintID, type),
		timeout : 60000,
		success : function(response) {
			if (seq !== chartPanel._loadSeq) {
				return;
			}
			var decoded = null;
			try {
				if (response && response.responseText && response.responseText.trim().length > 0) {
					decoded = Ext.decode(response.responseText);
				}
			} catch (e) {
				decoded = null;
			}
			if (decoded && Ext.isArray(decoded.Points)) {
				store.loadData(decoded);
				if (chartPanel.ownerCt && chartPanel.ownerCt.rendered && !chartPanel.rendered) {
					chartPanel.ownerCt.doLayout(false, true);
				}
				if (chartPanel.rendered && chartPanel.items && chartPanel.items.getCount() > 0) {
					var svgComp = chartPanel.items.get(0);
					if (svgComp && !svgComp.rendered) {
						chartPanel.doLayout(false, true);
					}
					if (svgComp && svgComp.rendered && svgComp.renderChart) {
						svgComp.renderChart();
					}
				}
			} else if (retryCount < 1) {
				ezScrum._loadBurndownStore.defer(600, null, [chartPanel, store, type, retryCount + 1]);
			}
		},
		failure : function() {
			if (seq !== chartPanel._loadSeq) {
				return;
			}
			if (retryCount < 1) {
				ezScrum._loadBurndownStore.defer(600, null, [chartPanel, store, type, retryCount + 1]);
			} else {
				Ext.example.msg('Server Error', 'Sorry, the connection is failure.');
			}
		}
	});
};

// StoryBurndowChart
ezScrum.StoryBurndownChart = Ext.extend(ezScrum.layout.Chart, {
	url			: 'getSprintBurndownChartData.do',
	title		: 'Story Burndown Chart',
	cls			: 'ezScrum_BurndownChartCard',
	anchor		: null,
	style		: '',
	height		: 300,
    sprintID	: '-1',
    initComponent : function() {
    	this.StoryStore = new Ext.data.JsonStore({
    		root:'Points',
    		fields: ['Date', 'IdealPoint', 'RealPoint']
    	});
    	
		var config = {
			items: [{
		        xtype: 'ezburndownchart',
		        store: this.StoryStore,
		        xField: 'Date',
		        yField: 'IdealPoint',
		        
		        series: [{
		            type: 'line',
		            displayName: 'Ideal Point',
		            yField: 'IdealPoint',
		            style: {
		                color: '#5b9bd5'
		            }
		        }, {
		            type:'line',
		            displayName: 'Real Point',
		            yField: 'RealPoint',
		            style: {
		                color: '#FF0000'
		        	}
		        }]
			}]
		}
		
		Ext.apply(this, Ext.apply(this.initialConfig, config));
		ezScrum.StoryBurndownChart.superclass.initComponent.apply(this, arguments);
	},
	setSprintID: function(sID) {
		this.sprintID = sID;
	},
	loadDataModel: function() {
		ezScrum._loadBurndownStore(this, this.StoryStore, 'story', 0);
	}
});
Ext.reg('StoryBurndownChart', ezScrum.StoryBurndownChart);


// TaskBurndowChart
ezScrum.TaskBurndownChart =  Ext.extend(ezScrum.layout.Chart, {
	url			: 'getSprintBurndownChartData.do',
	title		: 'Task Burndown Chart',
	cls			: 'ezScrum_BurndownChartCard',
	anchor		: null,
	style		: '',
	height		: 300,
    sprintID	: '-1',   
    initComponent : function() {
    	this.TaskStore = new Ext.data.JsonStore({
    		root:'Points',
    		fields: ['Date', 'IdealPoint', 'RealPoint']
    	});
    	
		var config = {
			items: [{
		        xtype: 'ezburndownchart',
		        store: this.TaskStore,
		        xField: 'Date',
		        yField: 'IdealPoint',
		        
		        series: [{
		            type: 'line',
		            displayName: 'Ideal Point',
		            yField: 'IdealPoint',
		            style: {
		                color: '#5b9bd5'
		            }
		        }, {
		            type:'line',
		            displayName: 'Real Point',
		            yField: 'RealPoint',
		            style: {
		                color: '#FF0000'
		        	}
		        }]
			}]
		}
		
		Ext.apply(this, Ext.apply(this.initialConfig, config));
		ezScrum.TaskBurndownChart.superclass.initComponent.apply(this, arguments);
	},
	setSprintID: function(sID) {
		this.sprintID = sID;
	},
	loadDataModel: function() {
		ezScrum._loadBurndownStore(this, this.TaskStore, 'task', 0);
	}
});
Ext.reg('TaskBurndownChar', ezScrum.TaskBurndownChart);


ezScrum.BurndownChartForm = Ext.extend(Ext.Panel, {
	frame		: true,
	border		: false,
	title		: 'Burndown Chart',
	cls			: 'ezScrum_BurndownChartForm',
	sprintID	: '-1',
	height		: 350,
	layout		: 'auto',
	bodyStyle	: 'padding: 5px',
	initComponent : function() {
		var config = {
			items: [{
				ref: 'StoryChart',
				xtype : 'StoryBurndownChart'
			}, {
				ref: 'TaskChart',
				xtype : 'TaskBurndownChar'
			}]
		}
		
		Ext.apply(this, Ext.apply(this.initialConfig, config));
		ezScrum.BurndownChartForm.superclass.initComponent.apply(this, arguments);
	},
	setSprintID: function(ID) {
		this.sprintID = ID;
	},
	loadDataModel: function() {
		if (this.rendered && ((this.StoryChart && !this.StoryChart.rendered) || (this.TaskChart && !this.TaskChart.rendered))) {
			this.doLayout(false, true);
		}
		this.StoryChart.setSprintID(this.sprintID);
		this.StoryChart.loadDataModel();
		
		this.TaskChart.setSprintID(this.sprintID);
		this.TaskChart.loadDataModel();
	}
});
Ext.reg('BurndownChartForm', ezScrum.BurndownChartForm);