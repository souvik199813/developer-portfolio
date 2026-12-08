package com.souvik.portfolio_backend.service.impl;
import com.souvik.portfolio_backend.model.StorageProvider;
import com.souvik.portfolio_backend.service.*;
import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
@Service
public class MediaStorageServiceImpl implements MediaStorageService {
    private final StorageProvider provider;private final Path root;private final String bucket;private final RestClient cloud;
    public MediaStorageServiceImpl(@Value("${portfolio.media.provider:LOCAL}") StorageProvider provider,@Value("${portfolio.media.local-directory:./portfolio-media}") String dir,@Value("${portfolio.media.supabase.url:}") String url,@Value("${portfolio.media.supabase.bucket:portfolio-media}") String bucket,@Value("${portfolio.media.supabase.service-role-key:}") String key,org.springframework.core.env.Environment environment){
        this.provider=provider;this.root=Path.of(dir).toAbsolutePath().normalize();this.bucket=bucket;
        if(environment.acceptsProfiles(org.springframework.core.env.Profiles.of("prod"))&&provider==StorageProvider.LOCAL)throw new IllegalStateException("Production media requires durable object storage");
        if(!bucket.matches("[a-z0-9][a-z0-9-]{0,62}"))throw new IllegalStateException("Invalid storage bucket");
        if(!url.isBlank()&&!key.isBlank()){
            URI uri=URI.create(url);if(!"https".equals(uri.getScheme())||uri.getHost()==null||!uri.getHost().matches("[a-z0-9]+\\.supabase\\.co")||uri.getUserInfo()!=null||uri.getPort()!=-1||uri.getQuery()!=null||uri.getFragment()!=null||!(uri.getPath().isEmpty()||uri.getPath().equals("/")))throw new IllegalStateException("Invalid Supabase project URL");
            var factory=new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build());factory.setReadTimeout(Duration.ofSeconds(20));
            cloud=RestClient.builder().baseUrl(url.replaceAll("/+$","")).requestFactory(factory).defaultHeader("Authorization","Bearer "+key).defaultHeader("apikey",key).build();
        }else cloud=null;
        if(provider==StorageProvider.OBJECT_STORAGE&&cloud==null)throw new IllegalStateException("Cloud storage configuration required");
        if(provider==StorageProvider.LOCAL){try{Files.createDirectories(root);if(Files.isSymbolicLink(root))throw new IOException();}catch(IOException e){throw new IllegalStateException("Cannot initialize media directory");}}
    }
    public StorageProvider provider(){return provider;}
    public String namespace(){return provider==StorageProvider.LOCAL?"local-v1":bucket;}
    private Path path(String namespace,String key){check(key);if(!"local-v1".equals(namespace)||Files.isSymbolicLink(root))throw unavailable();Path p=root.resolve(key);if(Files.isSymbolicLink(p))throw unavailable();return p;}
    private void check(String key){if(!key.matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(png|jpg|pdf)"))throw unavailable();}
    private void checkCloud(String namespace,String key){check(key);if(cloud==null||!bucket.equals(namespace))throw unavailable();}
    public void store(String key,byte[] bytes,String mime){
        try{if(provider==StorageProvider.LOCAL){Files.write(path(namespace(),key),bytes,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE,LinkOption.NOFOLLOW_LINKS);}
            else{checkCloud(bucket,key);cloud.post().uri("/storage/v1/object/{bucket}/{key}",bucket,key).header("x-upsert","false").contentType(MediaType.parseMediaType(mime)).body(bytes).retrieve().toBodilessEntity();}
        }catch(IOException|RuntimeException e){throw unavailable();}
    }
    public byte[] read(StorageProvider source,String namespace,String key){
        try{byte[] result;
            if(source==StorageProvider.LOCAL){try(var in=Files.newInputStream(path(namespace,key),LinkOption.NOFOLLOW_LINKS)){result=in.readNBytes(MediaFileValidator.MAX_BYTES+1);}}
            else{checkCloud(namespace,key);result=cloud.get().uri("/storage/v1/object/authenticated/{bucket}/{key}",namespace,key).exchange((req,res)->{if(!res.getStatusCode().is2xxSuccessful())throw unavailable();return res.getBody().readNBytes(MediaFileValidator.MAX_BYTES+1);});}
            if(result==null||result.length==0||result.length>MediaFileValidator.MAX_BYTES)throw unavailable();return result;
        }catch(IOException|RuntimeException e){throw unavailable();}
    }
    public void delete(StorageProvider source,String namespace,String key){
        try{if(source==StorageProvider.LOCAL)Files.deleteIfExists(path(namespace,key));else{checkCloud(namespace,key);cloud.method(HttpMethod.DELETE).uri("/storage/v1/object/{bucket}",namespace).contentType(MediaType.APPLICATION_JSON).body(Map.of("prefixes",List.of(key))).retrieve().toBodilessEntity();}}
        catch(IOException|RuntimeException e){throw unavailable();}
    }
    private static ResponseStatusException unavailable(){return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Media storage unavailable");}
}
