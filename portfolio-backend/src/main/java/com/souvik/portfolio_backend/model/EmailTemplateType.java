package com.souvik.portfolio_backend.model;
public enum EmailTemplateType {
    CONTACT_NOTIFICATION("New portfolio enquiry"),
    CONTACT_ACKNOWLEDGEMENT("Thank you for reaching out"),
    CONTACT_REPLY("Reply to your portfolio enquiry"),
    PASSWORD_RESET("Reset your portfolio password"),
    PASSWORD_RESET_SUCCESS("Portfolio password reset completed"),
    PASSWORD_CHANGED("Portfolio password changed"),
    ADMINISTRATOR_INVITATION("Your portfolio administrator account"),
    SECURITY_ALERT("Portfolio account security alert");
    private final String subject;
    EmailTemplateType(String subject){this.subject=subject;}
    public String subject(){return subject;}
}
