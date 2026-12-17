package com.souvik.portfolio_backend.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.souvik.portfolio_backend.dto.*;
import com.souvik.portfolio_backend.model.*;
import com.souvik.portfolio_backend.repository.*;
import com.souvik.portfolio_backend.service.*;
import com.souvik.portfolio_backend.service.impl.*;
import com.souvik.portfolio_backend.support.*;
import java.util.*;
import java.time.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import tools.jackson.databind.JsonNode;

class EmailTemplateContractUnitTest {

    private final EmailTemplateServiceImpl templates=new EmailTemplateServiceImpl();
    private final EmailService email=mock(EmailService.class);
    private final EmailNotifications sender=new EmailNotifications(email,templates,Runnable::run,"https://ui.example.test/");

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.EnumSource(EmailTemplateType.class)
    void templateContract(EmailTemplateType type) {
        String url=type==EmailTemplateType.PASSWORD_RESET ? sender.resetUrl("example") : sender.forgotUrl();
        var args=Map.of("name","Visitor <&>","reference","abc","email","user@example.test","subject","",
                "message","<b>Hi</b>","url",url,"password","must-stay-private");
        String rendered=templates.render(type,args);
        assertThat(rendered).startsWith("<!doctype html>").contains("charset=\"UTF-8\"","Developer Portfolio",
                "Visitor &lt;&amp;&gt;","</html>").doesNotContain("{{","<b>Hi</b>","must-stay-private");
        assertThatThrownBy(() -> templates.render(type,Map.of())).isInstanceOf(IllegalArgumentException.class);
        if(type==EmailTemplateType.PASSWORD_RESET) assertThat(rendered)
                .contains("href=\"https://ui.example.test/admin/reset-password#token=example\"");
        if(type==EmailTemplateType.ADMINISTRATOR_INVITATION) assertThat(rendered)
                .contains("https://ui.example.test/admin/forgot-password","No password is included");
        sender.send(type,"to@example.test","Visitor",args,null);
        verify(email).sendHtmlEmail(new EmailRequest("to@example.test","Visitor",type.subject(),rendered,null));
    }
}
