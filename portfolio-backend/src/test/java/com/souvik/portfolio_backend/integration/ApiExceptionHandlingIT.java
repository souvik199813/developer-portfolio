package com.souvik.portfolio_backend.integration;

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

class ApiExceptionHandlingIT extends BackendFixture {
    @Override protected int phase() { return 14; }

    private void safe(JsonNode response,String code) {
        assertThat(response.get("code").asString()).isEqualTo(code);
        assertThat(response.toString()).doesNotContain("private-detail","Exception","stackTrace",
                "org.hibernate","SQLState","passwordHash","accessToken");
    }

    @Test void missingMalformedBlankAndWrongMediaType() throws Exception {
        for(String body : List.of("","{","null")) {
            var response=mvc.perform(post(ADMIN+"profiles").header("Authorization","Bearer "+bearer)
                    .contentType("application/json").content(body)).andExpect(status().isBadRequest())
                    .andReturn().getResponse();
            safe(JSON.readTree(response.getContentAsByteArray()),"HTTP_400");
        }
        var bad=profileBody();
        bad.put("fullName"," ");
        bad.put("headline","a".repeat(301));
        bad.put("email","private-detail");
        var response=api(post(ADMIN+"profiles"),bad,400);
        safe(response,"VALIDATION_FAILED");
        assertThat(response.get("errors").size()).isGreaterThanOrEqualTo(3);
        for(var v:response.get("errors")) assertThat(v.get("message").asString()).isEqualTo("Invalid value.");
        var invalid=mvc.perform(post(ADMIN+"profiles").contentType("text/plain").content("private-detail")
                .header("Authorization","Bearer "+bearer)).andExpect(status().isUnsupportedMediaType())
                .andReturn().getResponse();
        safe(JSON.readTree(invalid.getContentAsByteArray()),"HTTP_415");
    }

    @Test void routeParametersConflictsAndConstraints() throws Exception {
        String path=ADMIN+"profiles";
        safe(api(get(path+"/invalid"),null,400),"HTTP_400");
        safe(api(get(path+"/"+UUID.randomUUID()),null,404),"NOT_FOUND");
        safe(api(get(path+"?page=-1"),null,400),"BAD_REQUEST");
        safe(api(delete(path),null,405),"HTTP_405");
        var input=profileBody();
        String id=createId("profiles",input);
        safe(api(post(path),input,409),"DATA_CONFLICT");
        input.put("version",12);
        safe(api(put(path+"/"+id),input,409),"CONFLICT");
        input.put("experienceStartDate","not-a-date");
        safe(api(put(path+"/"+id),input,400),"HTTP_400");
        safe(api(patch(path+"/"+id+"/status"),fields("status","unknown","version",0),400),"HTTP_400");
        safe(call(get(path),null,null,401),"UNAUTHORIZED");
        var admin=login(account(AdminRole.ADMIN).getEmail(),password);
        safe(call(get(USERS),null,admin.get("accessToken").asString(),403),"FORBIDDEN");
    }

    @Test void controlledServerAndSizeFailuresAreRedacted() throws Exception {
        var handler=new com.souvik.portfolio_backend.exception.GlobalExceptionHandler();
        for(int status:List.of(413,500)) {
            var request=new org.springframework.web.context.request.ServletWebRequest(
                    new org.springframework.mock.web.MockHttpServletRequest(),new org.springframework.mock.web.MockHttpServletResponse());
            var failure=new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatusCode.valueOf(status),"private-detail");
            var response=handler.handleException(failure,request);
            assertThat(response.getStatusCode().value()).isEqualTo(status);
            safe(JSON.valueToTree(response.getBody()),"HTTP_"+status);
        }
    }
}
