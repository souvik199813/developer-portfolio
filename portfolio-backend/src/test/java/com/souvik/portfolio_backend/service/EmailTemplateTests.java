package com.souvik.portfolio_backend.service;
import com.souvik.portfolio_backend.model.EmailTemplateType;
import com.souvik.portfolio_backend.service.impl.EmailTemplateServiceImpl;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class EmailTemplateTests {
    @Test void visitorTextIsEscapedAndNotReinterpreted(){
        var s=new EmailTemplateServiceImpl();var html=s.render(EmailTemplateType.CONTACT_ACKNOWLEDGEMENT,Map.of("name","<script>{{reference}}</script>","reference","id"));
        assertFalse(html.contains("<script>"));assertTrue(html.contains("&lt;script&gt;{{reference}}&lt;/script&gt;"));
    }
    @Test void rejectsNonHttpResetLink(){assertThrows(IllegalArgumentException.class,()->new EmailTemplateServiceImpl().render(EmailTemplateType.PASSWORD_RESET,Map.of("name","Admin","url","javascript:alert(1)")));}
    @Test void allTemplatesRender(){var service=new EmailTemplateServiceImpl();for(var type:EmailTemplateType.values())assertFalse(service.render(type,Map.of("name","Admin","email","admin@example.com","subject","Hello","message","Message","reference","id","url","https://example.com/reset#token=test")).contains("{{"));}
}
