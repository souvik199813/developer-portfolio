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
import com.souvik.portfolio_backend.exception.EmailSendingException;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class EmailProviderUnitTest {

    private final EmailRequest message = new EmailRequest("user@example.test","Name","Topic","<p>Body</p>","from@example.test");

    @Test void disabledOrInvalidNeverCallsTransport() {
        var client=mock(RestClient.class);
        assertThatThrownBy(() -> new EmailServiceImpl(client,false,"","").sendHtmlEmail(message))
                .isInstanceOf(EmailSendingException.class);
        var enabled=new EmailServiceImpl(client,true,"Fixture","sender@example.test");
        assertThatThrownBy(() -> enabled.sendHtmlEmail(new EmailRequest("bad",null,"bad\nheader","x",null)))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(client);
    }

    @Test void providerRequestAndAcceptance() {
        var builder=RestClient.builder().baseUrl("https://mail.example.test");
        var server=MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo("https://mail.example.test/v3/smtp/email")).andExpect(method(HttpMethod.POST))
                .andExpect(org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath("$.sender.email").value("sender@example.test"))
                .andExpect(org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath("$.to[0].email").value(message.recipientEmail()))
                .andExpect(org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath("$.replyTo.email").value(message.replyToEmail()))
                .andExpect(org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath("$.subject").value("Topic"))
                .andRespond(withStatus(HttpStatus.CREATED).contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .body("{\"messageId\":\"fixture\"}"));
        var service=new EmailServiceImpl(builder.build(),true,"Fixture","sender@example.test");
        assertThat(service.sendHtmlEmail(message)).isEqualTo("fixture");
        server.verify();
    }

    @Test void rejectsTimeoutMissingReceiptAndProviderFailure() {
        var builder=RestClient.builder().baseUrl("https://mail.example.test");
        var server=MockRestServiceServer.bindTo(builder).build();
        server.expect(anything()).andRespond(withException(new java.net.SocketTimeoutException("private detail")));
        server.expect(anything()).andRespond(withStatus(HttpStatus.CREATED).contentType(org.springframework.http.MediaType.APPLICATION_JSON).body("{}"));
        server.expect(anything()).andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE).body("private detail"));
        var service=new EmailServiceImpl(builder.build(),true,"Fixture","sender@example.test");
        for(int i=0;i<3;i++) assertThatThrownBy(() -> service.sendHtmlEmail(message))
                .isInstanceOf(EmailSendingException.class).hasMessageNotContaining("private detail");
        server.verify();
    }
}
