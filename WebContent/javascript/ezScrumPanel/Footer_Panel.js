Ext.ns('ezScrum');

ezScrum.FooterPanel = new Ext.Panel({
	region			: 'south',		// position
	
	id				: 'foot_panel',
	collapsible		: false,
	animCollapse	: false,
	animate			: false,
	hideCollapseTool: true,
	rootVisible		: false,
	lines			: false,
	frame			: false,
	border			: false,
    height			: 60,
    minSize			: 40,
    maxSize			: 40,
    lines			: false,
    items : [{
    	html:'<center><font size="2"><span id="FooterSystemVersion">ezScrum</span>, the ezScrum Team, Software Systems Lab, NTUT</font></center>' +
    		 '<center><font size="2">contact[at]scrum[dot]tw</font></center>'+
    		 '<center><font size="2">Science and Research Building Room 1321, No.1, Sec. 3, Jhongsiao E. Rd., Taipei City, Taiwan. 886 2 27712171 to 4263 &copy;<span id="FooterCopyrightYear">2009-2026</span></font></center>'
    }],
    listeners: {
    	afterrender: function() {
    		Ext.Ajax.request({
    			url: 'GetTopTitleInfo.do',
    			success: function(response) {
    				var obj = Ext.util.JSON.decode(response.responseText);
    				if (obj && obj.SystemVersion) {
    					var el = Ext.getDom('FooterSystemVersion');
    					if (el) {
    						el.innerHTML = Ext.util.Format.htmlEncode(obj.SystemVersion);
    					}
    				}
    				if (obj && obj.SystemCopyrightYear) {
    					var yearEl = Ext.getDom('FooterCopyrightYear');
    					if (yearEl) {
    						yearEl.innerHTML = Ext.util.Format.htmlEncode(obj.SystemCopyrightYear);
    					}
    				}
    			}
    		});
    	}
    }
});