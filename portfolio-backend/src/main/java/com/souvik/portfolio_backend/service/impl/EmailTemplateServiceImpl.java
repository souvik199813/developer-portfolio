package com.souvik.portfolio_backend.service.impl;
import com.souvik.portfolio_backend.model.EmailTemplateType;
import com.souvik.portfolio_backend.service.EmailTemplateService;
import java.util.*;
import java.util.regex.*;
import java.nio.charset.StandardCharsets;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;
@Service
public class EmailTemplateServiceImpl implements EmailTemplateService {
    private static final Pattern SLOT=Pattern.compile("\\{\\{([a-zA-Z]+)}}");
    private final Map<EmailTemplateType,String> templates=new EnumMap<>(EmailTemplateType.class);
    public EmailTemplateServiceImpl(){
        for(var type:EmailTemplateType.values()){
            try(var in=new ClassPathResource("templates/email/"+type.name().toLowerCase(Locale.ROOT).replace('_','-')+".html").getInputStream()){
                templates.put(type,new String(in.readAllBytes(),StandardCharsets.UTF_8));
            }catch(java.io.IOException e){throw new IllegalStateException("Missing email template: "+type,e);}
        }
    }
    public String render(EmailTemplateType type,Map<String,String> values){
        Matcher m=SLOT.matcher(templates.get(type)); StringBuffer result=new StringBuffer();
        while(m.find()){
            String value=values.get(m.group(1));
            if(value==null)throw new IllegalArgumentException("Missing template value: "+m.group(1));
            if("url".equals(m.group(1))){var uri=java.net.URI.create(value);if(uri.getHost()==null||uri.getUserInfo()!=null||!("https".equals(uri.getScheme())||("http".equals(uri.getScheme())&&List.of("localhost","127.0.0.1").contains(uri.getHost()))))throw new IllegalArgumentException("Invalid email URL");}
            m.appendReplacement(result,Matcher.quoteReplacement(HtmlUtils.htmlEscape(value)));
        }
        m.appendTail(result);return result.toString();
    }
}
