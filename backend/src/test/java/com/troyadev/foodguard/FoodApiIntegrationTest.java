package com.troyadev.foodguard;
import com.jayway.jsonpath.JsonPath;
import java.net.URI;
import java.net.http.*;
import java.time.*;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class FoodApiIntegrationTest {
    @LocalServerPort int port;
    @Autowired Clock clock;
    @Autowired JdbcTemplate db;
    @Autowired JwtEncoder encoder;
    private final HttpClient client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private record Account(String username,String token,long id){}
    private record Response(int status,String body){}
    private Response req(String method,String path,String token,String body)throws Exception{
        var b=HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+"/api"+path)).timeout(Duration.ofSeconds(20));
        if(token!=null)b.header("Authorization","Bearer "+token);
        if(body!=null)b.header("Content-Type","application/json");
        var r=client.send(b.method(method,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());
        return new Response(r.statusCode(),r.body());
    }
    private String credentials(String user,String password){return "{\"username\":\""+user+"\",\"password\":\""+password+"\"}";}
    private Response expect(int status,String method,String path,String token,String body)throws Exception{
        var r=req(method,path,token,body);assertEquals(status,r.status(),method+" "+path+" -> "+r.body());return r;
    }
    private String str(Response r,String path){return JsonPath.<String>read(r.body(),path);}
    private long num(Response r,String path){return JsonPath.<Number>read(r.body(),path).longValue();}
    private double dec(Response r,String path){return JsonPath.<Number>read(r.body(),path).doubleValue();}
    private Account account()throws Exception{
        String username="u_"+UUID.randomUUID().toString().replace("-","").substring(0,20);
        var r=expect(201,"POST","/auth/register",null,credentials(username,"ExamplePass123"));
        return new Account(username,str(r,"$.token"),num(r,"$.userId"));
    }
    private String food(String name,String category,String storage,long days,String price){
        LocalDate today=LocalDate.now(clock);return foodDates(name,category,storage,today.minusDays(10),today.plusDays(days),price,"1.250");
    }
    private String foodDates(String name,String category,String storage,LocalDate purchase,LocalDate expiry,String price,String quantity){
        return """
            {"name":"%s","category":"%s","storageLocation":"%s","quantity":%s,"unit":"BOX","purchasePrice":%s,"purchaseDate":"%s","expirationDate":"%s"}
            """.formatted(name,category,storage,quantity,price,purchase,expiry);
    }
    private long create(Account a,String name,String category,String storage,long days,String price)throws Exception{
        return num(expect(201,"POST","/foods",a.token(),food(name,category,storage,days,price)),"$.id");
    }
    private Response finish(Account a,long id,String status)throws Exception{return expect(200,"PATCH","/foods/"+id+"/status",a.token(),"{\"status\":\""+status+"\"}");}
    @Test void registerLoginDuplicateAndHash()throws Exception{
        var a=account();String hash=db.queryForObject("select password_hash from users where id=?",String.class,a.id());
        assertNotNull(hash);assertTrue(hash.startsWith("$2"));assertNotEquals("ExamplePass123",hash);
        var login=expect(200,"POST","/auth/login",null,credentials(a.username().toUpperCase(java.util.Locale.ROOT),"ExamplePass123"));
        assertEquals(a.id(),num(login,"$.userId"));assertFalse(login.body().contains("password"));
        expect(409,"POST","/auth/register",null,credentials(a.username(),"ExamplePass123"));
        expect(401,"POST","/auth/login",null,credentials(a.username(),"IncorrectPass123"));
        expect(400,"POST","/auth/register",null,credentials("bad user","short"));
        expect(400,"POST","/auth/register",null,credentials("unicode_user","中".repeat(30)));
    }
    @Test void tokenRequiredAndInvalidOrExpiredRejected()throws Exception{
        expect(401,"GET","/foods",null,null);expect(401,"GET","/dashboard","garbage",null);
        var a=account();String[] parts=a.token().split("\\.");String sig=parts[2];parts[2]=(sig.startsWith("A")?"B":"A")+sig.substring(1);
        expect(401,"GET","/foods",String.join(".",parts),null);
        var claims=JwtClaimsSet.builder().issuer("foodguard").subject(Long.toString(a.id())).issuedAt(clock.instant().minusSeconds(500)).expiresAt(clock.instant().minusSeconds(300)).build();
        var expired=encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue();
        expect(401,"GET","/foods",expired,null);
    }
    @Test void crudAndOwnerIsolation()throws Exception{
        var a=account();var b=account();long id=create(a,"Milk","DAIRY","REFRIGERATED",2,"5.20");
        assertEquals("Milk",str(expect(200,"GET","/foods/"+id,a.token(),null),"$.name"));
        for(String method:new String[]{"GET","PUT","DELETE"})expect(404,method,"/foods/"+id,b.token(),method.equals("PUT")?food("Foreign","DAIRY","REFRIGERATED",2,"0.00"):null);
        expect(404,"PATCH","/foods/"+id+"/status",b.token(),"{\"status\":\"WASTED\"}");
        assertEquals(0,num(expect(200,"GET","/dashboard",b.token(),null),"$.activeCount"));
        assertEquals("Edited",str(expect(200,"PUT","/foods/"+id,a.token(),food("Edited","DAIRY","FROZEN",3,"8.20")),"$.name"));
        expect(204,"DELETE","/foods/"+id,a.token(),null);expect(404,"GET","/foods/"+id,a.token(),null);
    }
    @Test void expiryFefoAndCombinedFilters()throws Exception{
        var a=account();long expired=create(a,"Expired","FRUIT","REFRIGERATED",-1,"1.00");long valid=create(a,"Valid","FRUIT","REFRIGERATED",4,"2.00");long soon=create(a,"Apple","FRUIT","REFRIGERATED",3,"3.00");long today=create(a,"Today","DAIRY","REFRIGERATED",0,"4.00");
        var r=expect(200,"GET","/foods",a.token(),null);
        assertEquals(today,num(r,"$[0].id"));assertEquals(soon,num(r,"$[1].id"));assertEquals(valid,num(r,"$[2].id"));assertEquals(expired,num(r,"$[3].id"));
        r=expect(200,"GET","/foods?q=app&category=FRUIT&storageLocation=REFRIGERATED&expiryStatus=SOON",a.token(),null);
        assertEquals(1,JsonPath.<java.util.List<?>>read(r.body(),"$").size());assertEquals(soon,num(r,"$[0].id"));
        r=expect(200,"GET","/dashboard",a.token(),null);assertEquals(4,num(r,"$.activeCount"));assertEquals(1,num(r,"$.validCount"));assertEquals(1,num(r,"$.soonCount"));assertEquals(1,num(r,"$.todayCount"));assertEquals(1,num(r,"$.expiredCount"));assertEquals(expired,num(r,"$.expiredFoods[0].id"));assertEquals(3,JsonPath.<java.util.List<?>>read(r.body(),"$.recommendations").size());
    }
    @Test void lifecycleHistoryAndStatistics()throws Exception{
        var a=account();var b=account();long c=create(a,"Milk","DAIRY","REFRIGERATED",1,"3.00"),w=create(a,"Fruit","FRUIT","REFRIGERATED",-1,"7.50");
        assertEquals("CONSUMED",str(finish(a,c,"CONSUMED"),"$.status"));assertEquals("WASTED",str(finish(a,w,"WASTED"),"$.status"));
        expect(409,"PATCH","/foods/"+w+"/status",a.token(),"{\"status\":\"CONSUMED\"}");expect(409,"DELETE","/foods/"+w,a.token(),null);expect(409,"PUT","/foods/"+w,a.token(),food("New","FRUIT","REFRIGERATED",1,"0.00"));
        assertEquals(0,JsonPath.<java.util.List<?>>read(expect(200,"GET","/foods",a.token(),null).body(),"$").size());
        String month=YearMonth.now(clock).toString();var history=expect(200,"GET","/history?month="+month+"&status=WASTED",a.token(),null);assertEquals(1,JsonPath.<java.util.List<?>>read(history.body(),"$").size());assertEquals(w,num(history,"$[0].id"));
        var stats=expect(200,"GET","/statistics?month="+month,a.token(),null);assertEquals(1,num(stats,"$.consumedCount"));assertEquals(1,num(stats,"$.wastedCount"));assertEquals(50.0,dec(stats,"$.utilizationRate"),0.001);assertEquals(7.50,dec(stats,"$.totalLoss"),0.001);assertEquals("FRUIT",str(stats,"$.wasteByCategory[0].category"));
        assertNull(JsonPath.read(expect(200,"GET","/statistics",b.token(),null).body(),"$.utilizationRate"));
        assertEquals(0,JsonPath.<java.util.List<?>>read(expect(200,"GET","/history",b.token(),null).body(),"$").size());
    }
    @Test void invalidInputsRejected()throws Exception{
        var a=account();LocalDate d=LocalDate.now(clock);
        expect(400,"POST","/foods",a.token(),foodDates("Bad","OTHER","FROZEN",d,d.minusDays(1),"1.00","1"));
        expect(400,"POST","/foods",a.token(),foodDates("Bad","OTHER","FROZEN",d.plusDays(1),d.plusDays(2),"1.00","1"));
        expect(400,"POST","/foods",a.token(),foodDates("Bad","OTHER","FROZEN",d,d,"1.00","0"));
        expect(400,"POST","/foods",a.token(),foodDates("Bad","OTHER","FROZEN",d,d,"-0.01","1"));
        expect(400,"POST","/foods",a.token(),foodDates("Bad","OTHER","FROZEN",d,d,"1.001","1"));
        expect(400,"POST","/foods",a.token(),"{}");expect(400,"GET","/foods?category=INVALID",a.token(),null);expect(400,"GET","/statistics?month=2026-99",a.token(),null);
        long id=create(a,"Food","OTHER","FROZEN",0,"0.00");expect(400,"PATCH","/foods/"+id+"/status",a.token(),"{\"status\":\"ACTIVE\"}");
    }
}
