package com.troyadev.foodguard;
import com.jayway.jsonpath.JsonPath;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.time.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import static org.junit.jupiter.api.Assertions.*;

class FilePersistenceIntegrationTest {
    @TempDir Path temp;
    private final HttpClient client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private ConfigurableApplicationContext start(){
        String db=temp.resolve("restart-test").toAbsolutePath().toString().replace('\\','/');
        return new SpringApplicationBuilder(FoodGuardApplication.class).profiles("test").run(
            "--server.port=0","--spring.datasource.url=jdbc:h2:file:"+db,
            "--spring.jpa.hibernate.ddl-auto=update","--foodguard.jwt.secret=","--spring.jpa.open-in-view=false");
    }
    private String request(ConfigurableApplicationContext context,int status,String method,String path,String token,String body)throws Exception{
        String port=context.getEnvironment().getRequiredProperty("local.server.port");
        var b=HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+"/api"+path)).timeout(Duration.ofSeconds(20));
        if(token!=null)b.header("Authorization","Bearer "+token);
        if(body!=null)b.header("Content-Type","application/json");
        var r=client.send(b.method(method,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(status,r.statusCode(),method+" "+path+" -> "+r.body());return r.body();
    }
    @Test void recordsSurviveBackendRestart()throws Exception{
        String credentials="{\"username\":\"restart_user\",\"password\":\"TemporaryTest123\"}";
        long id;String oldToken;
        try(var first=start()){
            oldToken=JsonPath.<String>read(request(first,201,"POST","/auth/register",null,credentials),"$.token");
            LocalDate today=LocalDate.now(first.getBean(Clock.class));
            String payload="""
                {"name":"Milk","category":"DAIRY","storageLocation":"REFRIGERATED","quantity":1,"unit":"BOX","purchasePrice":8.50,"purchaseDate":"%s","expirationDate":"%s"}
                """.formatted(today,today.plusDays(3));
            id=JsonPath.<Number>read(request(first,201,"POST","/foods",oldToken,payload),"$.id").longValue();
        }
        assertTrue(Files.isRegularFile(temp.resolve("restart-test.mv.db")));
        try(var second=start()){
            request(second,401,"GET","/foods",oldToken,null);
            String token=JsonPath.<String>read(request(second,200,"POST","/auth/login",null,credentials),"$.token");
            String saved=request(second,200,"GET","/foods/"+id,token,null);
            assertEquals("Milk",JsonPath.<String>read(saved,"$.name"));
            assertEquals(8.50,JsonPath.<Number>read(saved,"$.purchasePrice").doubleValue(),0.001);
        }
    }
}
