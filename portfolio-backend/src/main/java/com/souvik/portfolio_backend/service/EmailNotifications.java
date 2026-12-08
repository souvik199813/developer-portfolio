package com.souvik.portfolio_backend.service;
import com.souvik.portfolio_backend.dto.EmailRequest;
import com.souvik.portfolio_backend.model.EmailTemplateType;
import java.net.URI;
import java.util.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.*;
import org.springframework.core.task.TaskExecutor;
import org.slf4j.*;
@Service
public class EmailNotifications {
    private static final Logger log=LoggerFactory.getLogger(EmailNotifications.class);
    private final EmailService email;private final EmailTemplateService templates;private final TaskExecutor executor;private final String frontend;
    public EmailNotifications(EmailService email,EmailTemplateService templates,@Qualifier("portfolioNotificationExecutor") TaskExecutor executor,@Value("${portfolio.email.frontend-url:http://localhost:4200}") String frontend){
        this.email=email;this.templates=templates;this.executor=executor;
        URI u=URI.create(frontend);if(u.getHost()==null||u.getUserInfo()!=null||u.getQuery()!=null||u.getFragment()!=null||!("https".equals(u.getScheme())||("http".equals(u.getScheme())&&List.of("localhost","127.0.0.1").contains(u.getHost()))))throw new IllegalStateException("Invalid portfolio frontend URL");
        this.frontend=frontend.replaceAll("/+$","");
    }
    public boolean enabled(){return email.isEnabled();}
    public String resetUrl(String token){return frontend+"/admin/reset-password#token="+token;}
    public String forgotUrl(){return frontend+"/admin/forgot-password";}
    public String send(EmailTemplateType type,String to,String name,Map<String,String> data,String replyTo){
        return email.sendHtmlEmail(new EmailRequest(to,name,type.subject(),templates.render(type,data),replyTo));
    }
    // Capture immutable scalar values only. Never send before database commit.
    public void afterCommit(EmailTemplateType type,String to,String name,Map<String,String> data,String replyTo){
        if(!enabled()||to==null||to.isBlank())return;
        Map<String,String> copy=Map.copyOf(data);
        if(!TransactionSynchronizationManager.isSynchronizationActive())throw new IllegalStateException("Transaction required for notification");
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization(){
            @Override public void afterCommit(){try{executor.execute(()->{try{send(type,to,name,copy,replyTo);}catch(RuntimeException e){log.warn("Email notification failed: {}",type);}});}catch(RuntimeException e){log.warn("Email notification queue unavailable: {}",type);}}
        });
    }
}
