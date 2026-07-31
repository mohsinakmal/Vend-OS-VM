package com.linkitsoft.vend_di_gent.Singleton;

public class TemplateManager {
    public enum UITemplate {
        OPTION_1,
        OPTION_2
    }

    private static TemplateManager instance;
    private UITemplate currentTemplate = UITemplate.OPTION_2; // Forced to Option 2

    private TemplateManager() {}

    public static synchronized TemplateManager getInstance() {
        if (instance == null) {
            instance = new TemplateManager();
        }
        return instance;
    }

    public UITemplate getCurrentTemplate() {
        return currentTemplate;
    }

    public void setCurrentTemplate(UITemplate template) {
        this.currentTemplate = template;
    }

    public boolean isOption1() {
        return currentTemplate == UITemplate.OPTION_1;
    }

    public boolean isOption2() {
        return currentTemplate == UITemplate.OPTION_2;
    }
}
