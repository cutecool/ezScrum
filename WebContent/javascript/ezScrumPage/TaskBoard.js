Ext.ns('ezScrum');
Ext.ns('ezScrum.TaskBoard');

// Task Board include 3 panel(Sprint Information, Burndown Chart, Card Panel)
// The extension point of TaskBoard only "Card Panel"
ezScrum.TaskBoardPage = Ext.extend( Ext.Panel, {
	id 			: 'TaskBoard_Page',
	layout 		: 'auto',
	autoScroll	: true,
	initComponent : function(){
		var boardPlugin = [{ptype: 'ezScrumInnerTaskBoard'}];
		
		// if there is a Task Board plug-in, replace the ezScrum "inner Task Board"
		// ezScrum.TaskBoard.CardPanel is in "TaskBoardCardPanel.jsp"
		// we have to make sure the plug-in would be generated before "ezScrum.TaskBoardPage" is shown 
		if( ezScrum.TaskBoard.CardPanel != ''){
			boardPlugin = [{ptype: ezScrum.TaskBoard.CardPanel}];
		}
		
		var config = {
				items: [
				        { ref: 'TaskBoard_SprintDescForm_ID', xtype: 'TaskBoard_SprintDescForm' },
				        { ref: 'TaskBoard_BurndownChartForm_ID', xtype: 'BurndownChartForm' }
		        ],
		        plugins: boardPlugin
		}
		
		this.addEvents('notifyReloadAllForm',
					   'notifyReloadSprintInfoForm',
					   'notifyReloadBurndownChartForm',
					   'notifyReloadTaskBoardCard',
					   'getOperatingSprintID');
		// seems Observer notify
		this.on('notifyReloadAllForm', this.reloadAllForm, this);
		this.on('notifyReloadSprintInfoForm', this.reloadSprintInfoForm, this);
		this.on('notifyReloadBurndownChartForm', this.reloadBurndownChartForm, this);
		this.on('notifyReloadTaskBoardCard', this.reloadTaskBoardCard, this);
		
		// get panel: TaskBoard_SprintDescForm ComboBox sprint ID
		this.on('getOperatingSprintID', this.getOperatingSprintID, this);
		
		Ext.apply(this, Ext.apply(this.initialConfig, config));
		ezScrum.TaskBoardPage.superclass.initComponent.apply(this, arguments);
	},
	listeners : {
		// init all items: 每次進入 TaskBoard 都重設為最新/目前 Sprint
		'show' : function(){
			if (this.rendered) {
				this.doLayout(false, true);
			}
			// Sprint Info
			this.TaskBoard_SprintDescForm_ID.setSprintID(undefined);
			this.TaskBoard_SprintDescForm_ID.loadDataModel();
			// Burndown Chart
			this.TaskBoard_BurndownChartForm_ID.setSprintID('-1');
			this.TaskBoard_BurndownChartForm_ID.loadDataModel();
			
			// Card Panel
			if(this.plugins != ''){
				this.plugins[0].fireEvent('initloadData', this);
			}
			this.syncChildrenWidth.defer(50, this);
		},
		'bodyresize' : function(panel, width) {
			this.syncChildrenWidth(width);
		}
	},
	syncChildrenWidth: function(width) {
		var w = (this.body && this.body.dom && this.body.dom.clientWidth > 0) ? this.body.dom.clientWidth : width;
		if (!w || w <= 0) {
			return;
		}
		if (this.TaskBoard_SprintDescForm_ID && this.TaskBoard_SprintDescForm_ID.rendered) {
			this.TaskBoard_SprintDescForm_ID.setWidth(w);
			this.TaskBoard_SprintDescForm_ID.doLayout(false, true);
		}
		if (this.TaskBoard_BurndownChartForm_ID && this.TaskBoard_BurndownChartForm_ID.rendered) {
			this.TaskBoard_BurndownChartForm_ID.setWidth(w);
			this.TaskBoard_BurndownChartForm_ID.doLayout(false, true);
			var renderCharts = function() {
				if (this.TaskBoard_BurndownChartForm_ID.StoryChart && this.TaskBoard_BurndownChartForm_ID.StoryChart.items) {
					var sc = this.TaskBoard_BurndownChartForm_ID.StoryChart.items.get(0);
					if (sc && sc.renderChart) { sc.renderChart(); }
				}
				if (this.TaskBoard_BurndownChartForm_ID.TaskChart && this.TaskBoard_BurndownChartForm_ID.TaskChart.items) {
					var tc = this.TaskBoard_BurndownChartForm_ID.TaskChart.items.get(0);
					if (tc && tc.renderChart) { tc.renderChart(); }
				}
			};
			renderCharts.defer(30, this);
		}
		var cardPanel = Ext.getCmp('TaskBoard_Card_Panel');
		if (cardPanel && cardPanel.rendered) {
			cardPanel.setWidth(w);
		}
	},
	preserveScroll: function(fn, scope) {
		var dom = (this.body && this.body.dom) ? this.body.dom : null;
		var scrollTop = dom ? dom.scrollTop : 0;
		var scrollLeft = dom ? dom.scrollLeft : 0;
		var result = fn.call(scope || this);
		if (dom) {
			dom.scrollTop = scrollTop;
			dom.scrollLeft = scrollLeft;
			(function() {
				if (dom) {
					dom.scrollTop = scrollTop;
					dom.scrollLeft = scrollLeft;
				}
			}).defer(0);
		}
		return result;
	},
    reloadAllForm: function(sprintID, userID) {
    	this.reloadSprintInfoForm(sprintID, false);
    	this.reloadBurndownChartForm(sprintID);
		this.reloadTaskBoardCard(sprintID, userID);
    },
    reloadSprintInfoForm: function(sprintID, preserveHandler) {
    	// reload TaskBoardSprintForm
    	this.TaskBoard_SprintDescForm_ID.setSprintID(sprintID);
    	this.TaskBoard_SprintDescForm_ID.loadDataModel(preserveHandler);
    },
    reloadBurndownChartForm: function(sprintID) {
    	// reload BurndownCharForm
    	this.TaskBoard_BurndownChartForm_ID.setSprintID(sprintID);
    	this.TaskBoard_BurndownChartForm_ID.loadDataModel();   	
    },
    reloadTaskBoardCard: function(sprintID, userID) {
    	console.log("reload task board");
    	if(this.plugins != ''){
    		// reload TaskBoardCardForm 
    		this.plugins[0].fireEvent('reloadData', sprintID, userID);
    	}
    },
    getOperatingSprintID: function( notifyObj ) {
    	var comboSprintID = this.TaskBoard_SprintDescForm_ID.getCombo_SprintID();
    	notifyObj.setOperatingSprintID( comboSprintID ); 
    }
});

var TaskBoardPage = new ezScrum.TaskBoardPage();