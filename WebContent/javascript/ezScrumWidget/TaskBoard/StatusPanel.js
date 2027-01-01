Ext.ns('ezScrum')

/**
 * 負責產生Non Checkout Out、CheckOut與Done三個欄位 並且只有相對應ID的Story或Task可以移動到這上面來
 * 
 * @param id
 * @return
 */

ezScrum.StatusColumn = Ext.extend(Ext.Panel, {
	border : true,
	bodyBorder : false,
	autoHeight : true,
	cls : 'TaskBoard_StatusCol',
	listeners : {
		render : function(panel) {
			var dropTarget = new Ext.dd.DropTarget(panel.body, {
				realTarget : panel,
				status : panel.status,
				ddGroup : panel.dragID,
				copy : false,
				overClass : 'over',
				add : function(component) {
					var targetPanel = this.realTarget;
					var page = Ext.getCmp('TaskBoard_Page');
					var apply = function() {
						targetPanel.add(component);
						targetPanel.doLayout();
						targetPanel.getParent().resetCellHeight();
					};
					if (page && page.preserveScroll) {
						page.preserveScroll(apply);
					} else {
						apply();
					}
				},
				insert : function(index, component) {
					var targetPanel = this.realTarget;
					var page = Ext.getCmp('TaskBoard_Page');
					var apply = function() {
						targetPanel.insert(index, component);
						targetPanel.doLayout();
						targetPanel.getParent().resetCellHeight();
					};
					if (page && page.preserveScroll) {
						page.preserveScroll(apply);
					} else {
						apply();
					}
				}
			});
		}
	},
	getParent : function() {
		return this.findParentBy(function(container, component) {
			return true;
		});
	},
	getAllElementHeight:function()
	{
		//取得底下每個Element的高度
		var h=0;
		for(var i=0;i<this.items.length;i++)
		{
			h+=this.get(i).getHeight();
		}
		return h;
	}
});
Ext.reg('ezScrumStatusColumn', ezScrum.StatusColumn);

function createStoryStatusPanel(storyID) {
	var statusPanel = new Ext.Panel( {
		defaultType : 'ezScrumStatusColumn',
		layout : 'auto',
		autoHeight : true,
		border : false,
		header : false,
		cls : 'TaskBoard_StatusRow',
		items : [ {
			id : storyID + '_new',
			dragID : storyID,
			status : 'new'
		}, {
			id : storyID + '_assigned',
			dragID : storyID,
			status : 'assigned'
		}, {
			id : storyID + '_closed',
			dragID : storyID,
			status : 'closed'
		} ],
		resetCellHeight : function() {
			// 由 CSS Flexbox 自動維持三欄等高，避免不同解析度/縮放比例下 setHeight(0) 或裁切卡片
			for (var i = 0; i < this.items.length; i++) {
				var col = this.get(i);
				if (col && col.el) {
					col.el.setStyle({ height: 'auto', width: '' });
				}
				if (col && col.body) {
					col.body.setStyle({ height: 'auto', width: '' });
				}
			}
		}
	});
	return statusPanel;
}