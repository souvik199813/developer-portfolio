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
import org.springframework.mock.env.MockEnvironment;
import org.springframework.web.server.ResponseStatusException;

class MediaStorageUnitTest {

    @org.junit.jupiter.api.io.TempDir java.nio.file.Path temp;
    private final String key=UUID.randomUUID()+".png";
    private final byte[] bytes={1,2,3,4};

    private MediaStorageServiceImpl local() {
        return new MediaStorageServiceImpl(StorageProvider.LOCAL,temp.resolve("media").toString(),"","fixture","",new MockEnvironment());
    }

    @Test void localLifecycleAndConfinement() throws Exception {
        var service=local();
        assertThat(temp.resolve("media")).isDirectory();
        service.store(key,bytes,"image/png");
        assertThat(service.read(StorageProvider.LOCAL,service.namespace(),key)).isEqualTo(bytes);
        for(String invalid:List.of("../"+key,"bad","sub/"+key,"","file.zip")) {
            assertThatThrownBy(() -> service.store(invalid,bytes,"image/png")).isInstanceOf(ResponseStatusException.class);
        }
        assertThat(temp.resolve(key)).doesNotExist();
        assertThatThrownBy(() -> service.read(StorageProvider.LOCAL,"other",key)).isInstanceOf(ResponseStatusException.class);
        service.delete(StorageProvider.LOCAL,service.namespace(),key);
        service.delete(StorageProvider.LOCAL,service.namespace(),key);
        assertThatThrownBy(() -> service.read(StorageProvider.LOCAL,service.namespace(),key)).isInstanceOf(ResponseStatusException.class);
    }

    @Test void concurrentWritesNeverOverwrite() throws Exception {
        var service=local();
        var pool=Executors.newFixedThreadPool(2);
        var barrier=new CyclicBarrier(2);
        try {
            Callable<Boolean> task=() -> {
                barrier.await(3,TimeUnit.SECONDS);
                try { service.store(key,bytes,"image/png"); return true; }
                catch(ResponseStatusException e) { return false; }
            };
            var a=pool.submit(task);
            var b=pool.submit(task);
            assertThat(List.of(a.get(5,TimeUnit.SECONDS),b.get(5,TimeUnit.SECONDS))).containsExactlyInAnyOrder(true,false);
            assertThat(service.read(StorageProvider.LOCAL,service.namespace(),key)).isEqualTo(bytes);
        } finally { pool.shutdownNow(); }
    }

    @Test void simulatedCloudContractAndSafeFailures() {
        // Keep the real request mapping but replace the entire transport before constructing the adapter.
        String secret=UUID.randomUUID().toString();
        var builder=RestClient.builder().baseUrl("https://storage.example.test");
        var server=MockRestServiceServer.bindTo(builder).build();
        var intercepted=mock(RestClient.Builder.class,RETURNS_SELF);
        when(intercepted.build()).thenAnswer(inv -> builder.build());
        when(intercepted.defaultHeader(anyString(),any(String[].class))).thenAnswer(inv -> {
            builder.defaultHeader(inv.getArgument(0), (String[]) inv.getRawArguments()[1]);
            return intercepted;
        });
        MediaStorageServiceImpl service;
        try(var factory=mockStatic(RestClient.class)) {
            factory.when(RestClient::builder).thenReturn(intercepted);
            service=new MediaStorageServiceImpl(StorageProvider.OBJECT_STORAGE,temp.toString(),
                    "https://fixture.supabase.co","fixture",secret,new MockEnvironment());
        }
        String url="https://storage.example.test/storage/v1/object/";
        server.expect(requestTo(url+"fixture/"+key)).andExpect(method(HttpMethod.POST))
                .andExpect(org.springframework.test.web.client.match.MockRestRequestMatchers.header("Authorization","Bearer "+secret)).andExpect(org.springframework.test.web.client.match.MockRestRequestMatchers.header("apikey",secret))
                .andExpect(org.springframework.test.web.client.match.MockRestRequestMatchers.header("x-upsert","false")).andExpect(org.springframework.test.web.client.match.MockRestRequestMatchers.content().bytes(bytes)).andRespond(withSuccess());
        server.expect(requestTo(url+"authenticated/fixture/"+key)).andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(bytes,org.springframework.http.MediaType.IMAGE_PNG));
        server.expect(requestTo(url+"fixture")).andExpect(method(HttpMethod.DELETE))
                .andExpect(org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath("$.prefixes[0]").value(key)).andRespond(withSuccess());
        for(var status:List.of(HttpStatus.NOT_FOUND,HttpStatus.UNAUTHORIZED,HttpStatus.INTERNAL_SERVER_ERROR))
            server.expect(anything()).andRespond(withStatus(status).body("private provider detail"));
        server.expect(anything()).andRespond(withException(new java.net.SocketTimeoutException("timeout")));
        service.store(key,bytes,"image/png");
        assertThat(service.read(service.provider(),service.namespace(),key)).isEqualTo(bytes);
        service.delete(service.provider(),service.namespace(),key);
        for(int i=0;i<4;i++) {
            assertThatThrownBy(() -> service.read(service.provider(),"fixture",key))
                    .isInstanceOf(ResponseStatusException.class).hasMessageContaining("503")
                    .hasMessageNotContaining(secret).hasMessageNotContaining("private provider detail");
        }
        assertThatThrownBy(() -> service.delete(service.provider(),"wrong",key)).isInstanceOf(ResponseStatusException.class);
        server.verify();
    }
}
