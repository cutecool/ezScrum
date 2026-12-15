var SummaryPage = new Ext.Panel({
	id 			: 'Summary_Page',
	layout 		: 'anchor',
	autoScroll	: true,
    items: [
		{ ref: 'Summary_ProjectDesc_Form_ID', xtype: 'ProjectDescForm'},
		{ ref: 'Summary_TaskBoardDesc_Form_ID', xtype:	'TaskBoardDescForm'},
		{ ref: 'Summary_BurndownChart_Form_ID', xtype: 'BurndownChartForm'}
    ],
	listeners : {
		'show' : function() {
			this.Summary_ProjectDesc_Form_ID.loadDataModel();
			this.Summary_TaskBoardDesc_Form_ID.loadDataModel();
			this.Summary_BurndownChart_Form_ID.loadDataModel();
			this.syncChildrenLayout.defer(50, this);
		},
		'bodyresize' : function() {
			this.syncChildrenLayout();
		}
	},
	syncChildrenLayout : function() {
		if (this.Summary_ProjectDesc_Form_ID && this.Summary_ProjectDesc_Form_ID.rendered) {
			this.Summary_ProjectDesc_Form_ID.doLayout(false, true);
		}
		if (this.Summary_TaskBoardDesc_Form_ID && this.Summary_TaskBoardDesc_Form_ID.rendered) {
			this.Summary_TaskBoardDesc_Form_ID.doLayout(false, true);
		}
		if (this.Summary_BurndownChart_Form_ID && this.Summary_BurndownChart_Form_ID.rendered) {
			var renderCharts = function() {
				if (this.Summary_BurndownChart_Form_ID.StoryChart && this.Summary_BurndownChart_Form_ID.StoryChart.items) {
					var sc = this.Summary_BurndownChart_Form_ID.StoryChart.items.get(0);
					if (sc && sc.renderChart) { sc.renderChart(); }
				}
				if (this.Summary_BurndownChart_Form_ID.TaskChart && this.Summary_BurndownChart_Form_ID.TaskChart.items) {
					var tc = this.Summary_BurndownChart_Form_ID.TaskChart.items.get(0);
					if (tc && tc.renderChart) { tc.renderChart(); }
				}
			};
			renderCharts.defer(30, this);
		}
	}
});