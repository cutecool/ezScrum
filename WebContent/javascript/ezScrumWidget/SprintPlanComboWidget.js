Ext.ns('ezScrum')

var SprintPlanComboStore = new Ext.data.Store({
	fields:[
	    {name : 'Id'}, 
	    {name : 'Info'},
	    {name : 'Edit'}
    ],
    reader : SprintPlanJsonReader,
    sortInfo: {field: "Id", direction: "DESC"}
});

ezScrum.SprintComboWidget = Ext.extend(Ext.form.ComboBox, {
	editable: false,
	url: 'GetSprintsComboInfo.do',
	triggerAction	: 'all',
	forceSelection	: true,
	mode	: 'local',
	store	: SprintPlanComboStore,
	valueField	: 'Info',
	displayField: 'Info',
	listeners : {
		'expand' : function(combo) {
			var blurField = function(el) {
				el.blur();
			}
			blurField.defer(10, this, [ combo.el ]);
		},
		'collapse' : function(combo) {
			var blurField = function(el) {
				el.blur();
			}
			blurField.defer(10, this, [ combo.el ]);
		},
		'render': function() {
			this.loadDataModel();
		}
	},
	loadDataModel: function() {
		var obj = this;
		Ext.Ajax.request({
			url: obj.url,
			success : function(response) {
				var data = Ext.decode(response.responseText);
				ThisSprintStore.loadData(data);							// get this sprint info
				obj.getStore().loadData(data);							// get all sprints info
				obj.setCurrentSprintCombo(ThisSprintStore, obj.getStore(), data.CurrentSprint);	// set this sprint info to show
			},
			failure : function() {
				Ext.example.msg('Server Error', 'Sorry, the connection is failure.');
			}
		});
	},
	setCurrentSprintCombo: function(thisSprintStore, SprintsStore, currentSprint) {
		var thisSprintID = currentSprint ? currentSprint.Id : (thisSprintStore.getCount() > 0 ? thisSprintStore.getAt(0).get('Id') : 0);
		var thisSprintInfo = currentSprint ? currentSprint.Info : (thisSprintStore.getCount() > 0 ? thisSprintStore.getAt(0).get('Info') : 'Sprint None');
		if (thisSprintID > 0 && SprintsStore.getCount() > 0) {
			var thisRecord;
			SprintsStore.each(function (record) {
				if (record.get('Id') == thisSprintID) {
					thisRecord = record;
					return false;
				}
			});
			
			if (thisRecord) {
				this.selectedIndex = SprintsStore.indexOfId(thisRecord.get('Id'));
			} else {
				this.selectedIndex = 0;
			}
			this.originalValue = SprintsStore.getAt(this.selectedIndex).get('Info');
		} else {
			this.selectedIndex = 0;
			this.originalValue = thisSprintInfo;
		}
		
		this.reset();
	},
	setCurrentSprintID: function(sprintID) {
		var store = this.getStore();
		if (sprintID > 0 && store.getCount() > 0) {
			var idx = store.indexOfId(sprintID);
			if (idx < 0) {
				idx = 0;
			}
			this.selectedIndex = idx;
			this.originalValue = store.getAt(this.selectedIndex).get('Info');
		} else if (ThisSprintStore.getCount() > 0) {
			this.originalValue = ThisSprintStore.getAt(0).get('Info');
		}
		
		this.reset();
	}
});

Ext.reg('SprintComboWidget', ezScrum.SprintComboWidget);