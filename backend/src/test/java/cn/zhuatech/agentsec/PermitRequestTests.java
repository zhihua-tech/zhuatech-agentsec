/* Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ */
package cn.zhuatech.agentsec;
import org.junit.jupiter.api.*; import org.springframework.beans.factory.annotation.Autowired; import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc; import org.springframework.boot.test.context.SpringBootTest; import org.springframework.http.MediaType; import org.springframework.test.web.servlet.MockMvc; import java.util.regex.*; import java.util.*; import java.util.concurrent.*; import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*; import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
/**
 * 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。
 */
@SpringBootTest @AutoConfigureMockMvc class PermitRequestTests {
    @Autowired MockMvc mvc;
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private String token(String u,String p)throws Exception{String json=mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"username\":\""+u+"\",\"password\":\""+p+"\"}")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();Matcher matcher=Pattern.compile("\\\"token\\\":\\\"([^\\\"]+)\\\"").matcher(json);if(!matcher.find())throw new AssertionError("登录响应中缺少 token");return matcher.group(1);}
@Autowired tools.jackson.databind.json.JsonMapper json;
    @Autowired org.springframework.jdbc.core.JdbcTemplate sql;
    String worker,reviewer,other;
    String root="/api/agentsec/permits";

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @BeforeEach void actorLogin()throws Exception{
        worker=token("operator","Demo@2026");
        reviewer=token("quality","Demo@2026");
        other=token("planner","Demo@2026");
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    Map<String,Object> command(String number){
        return new HashMap<>(Map.of("sequenceNo",number,"agent","BOT-A","toolKey","inventory","releaseTag","R18",
                "resource","COUNTER01","operation","READ"));
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    tools.jackson.databind.JsonNode execute(String actor,String path,Object body,int code)throws Exception{
        var call=body==null?get(root+path):post(root+path).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body));
        var response=mvc.perform(call.header("Authorization","Bearer "+actor)).andReturn().getResponse();
        Assertions.assertEquals(code,response.getStatus(),path+" "+response.getContentAsString().substring(0,
            Math.min(response.getContentAsString().length(),85)));
        return code==200?json.readTree(response.getContentAsString()).get("data"):null;
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    long issue(String actor,int quota)throws Exception{
        var data=command("R");
        data.remove("sequenceNo");
        data.put("externalNo",UUID.randomUUID().toString());
        data.put("quota",quota);
        data.put("justification","库位核对");
        data.put("minutes",30);
        long id=execute(actor,"",data,200).get("permit").get("id").asLong();
        execute(actor,"",data,409);
        return id;
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    Map<String,Object> vote(String action,long version){
        return Map.of("action",action,"version",version,"note","已复核");
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Test void differentActorsAndVersionedReviewAreMandatory() throws Exception{
        long id=issue(worker,2);
        String review="/"+id+"/review";
        execute(other,"/"+id,null,404);
        execute(other,"/"+id+"/check",command("F1"),404);
        execute(worker,review,vote("APPROVE",0),403);
        execute(reviewer,review,vote("APPROVE",0),200);
        execute(reviewer,review,vote("REVOKE",0),409);
        execute(reviewer,"/"+id+"/check",command("F2"),404);
        execute(worker,review,vote("REVOKE",1),200);
        var check=execute(worker,"/"+id+"/check",command("F3"),200);
        Assertions.assertEquals("REVOKED",check.get("reason").asText());
        Assertions.assertEquals(4,execute(worker,"/"+id,null,200).get("count").asInt());
        long own=issue(reviewer,1);
        execute(reviewer,"/"+own+"/review",vote("APPROVE",0),403);
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Test void expiryBlocksBothPendingAndGranted()throws Exception{
        for(boolean active:List.of(false,true)){
            long id=issue(worker,2);
            if(active)execute(reviewer,"/"+id+"/review",vote("APPROVE",0),200);
            sql.update("update agentsec_tool_permit set expires_at=? where id=?",java.sql.Timestamp.valueOf("2019-02-03 08:00:00"),id);
            Assertions.assertEquals("EXPIRED",execute(worker,"/"+id+"/check",command("M1"),200).get("reason").asText());
            Assertions.assertEquals("EXPIRED",execute(worker,"/"+id,null,200).get("ticket").get("status").asText());
            if(!active)execute(reviewer,"/"+id+"/review",vote("APPROVE",0),403);
        }
    }

}
