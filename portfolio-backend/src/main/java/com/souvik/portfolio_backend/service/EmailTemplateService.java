package com.souvik.portfolio_backend.service;
import com.souvik.portfolio_backend.model.EmailTemplateType;
import java.util.Map;
public interface EmailTemplateService { String render(EmailTemplateType type, Map<String,String> values); }
