/* Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ */
package cn.zhuatech.agentsec.service;

import cn.zhuatech.agentsec.common.BusinessException;
import cn.zhuatech.agentsec.model.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.util.*;

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
@Service
@Transactional(readOnly=true)
public class PermitDeskService {
    private static final String CODE="[A-Za-z0-9][A-Za-z0-9._:-]*";
    private final CurrentUserService session;
    private final EntityManager manager;
    private final ToolScopeAuthorizationService scope;

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public PermitDeskService(CurrentUserService session,EntityManager manager,ToolScopeAuthorizationService scope){
        this.session=session;
        this.manager=manager;
        this.scope=scope;
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public record Application(@NotBlank @Size(max=64) @Pattern(regexp=CODE) String externalNo,
            @NotBlank @Size(max=50) @Pattern(regexp=CODE) String agent,
            @NotBlank @Size(max=64) @Pattern(regexp=CODE) String toolKey,
            @NotBlank @Size(max=40) @Pattern(regexp=CODE) String releaseTag,
            @NotBlank @Size(max=120) @Pattern(regexp=CODE) String resource,
            @NotBlank @Pattern(regexp="READ|WRITE|REMOVE") String operation,
            @Min(1) @Max(50) int quota,@Min(1) @Max(1440) int minutes,
            @NotBlank @Size(max=200) String justification) {}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public record Review(@NotBlank @Pattern(regexp="APPROVE|DECLINE|REVOKE|CANCEL") String action,
                         @NotNull @PositiveOrZero Long version,@NotBlank @Size(max=200) String note){}
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public record Execution(@NotBlank @Size(max=64) @Pattern(regexp=CODE) String sequenceNo,
          @NotBlank @Size(max=50) @Pattern(regexp=CODE) String agent,
          @NotBlank @Size(max=64) @Pattern(regexp=CODE) String toolKey,
          @NotBlank @Size(max=40) @Pattern(regexp=CODE) String releaseTag,
          @NotBlank @Size(max=120) @Pattern(regexp=CODE) String resource,
          @NotBlank @Pattern(regexp="READ|WRITE|REMOVE") String operation){}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public record Ticket(ScopedPermit permit,String status,List<String> allowed){}
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public record Report(Ticket ticket,List<PermitCheck> history,int page,long count){}
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public record Grid(String actor,boolean reviewer,int page,long count,List<Ticket> items){}
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public record CheckResult(String decision,String reason,boolean replay,int remaining,Instant time){}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private static boolean reviewer(UserAccount u){
        return u.getRole()==UserAccount.Role.ADMIN||u.getRole()==UserAccount.Role.QUALITY;
    }
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private static String state(ScopedPermit p,Instant now){
        if(Set.of("PENDING","ACTIVE").contains(p.getStage())&&!now.isBefore(p.getExpiresAt()))return "EXPIRED";
        return p.getStage();
    }
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private Ticket ticket(ScopedPermit p,UserAccount u,Instant now){
        String status=state(p,now);
        boolean owner=u.getUsername().equals(p.getApplicant());
        List<String> buttons=switch(status){
            case "PENDING" -> owner?List.of("CANCEL"):reviewer(u)?List.of("APPROVE","DECLINE"):List.of();
            case "ACTIVE" -> owner?List.of("CHECK","REVOKE"):reviewer(u)?List.of("REVOKE"):List.of();
            default -> List.of();
        };
        return new Ticket(p,status,buttons);
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private ScopedPermit row(long id,boolean lock){
        var p=manager.find(ScopedPermit.class,id,lock?LockModeType.PESSIMISTIC_WRITE:LockModeType.NONE);
        var who=session.get();
        if(p==null||!reviewer(who)&&!who.getUsername().equals(p.getApplicant()))throw notFound();
        return p;
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private ResponseStatusException notFound(){return new ResponseStatusException(HttpStatus.NOT_FOUND,"授权单不存在");}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private int offset(int page){
        if(page<1||page>1000000)throw new BusinessException("页码错误");
        return (page-1)*20;
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public Grid list(String status,String q,int page){
        var person=session.get();
        var now=Instant.now();
        String sql=" from ScopedPermit p where 1=1";
        Map<String,Object> args=new HashMap<>();
        if(!reviewer(person)){
            sql+=" and p.applicant=:login";
            args.put("login",person.getUsername());
        }
        if(!"ALL".equals(status)){
            if(!Set.of("ACTIVE","PENDING","EXPIRED","REVOKED","DECLINED","CANCELLED","EXHAUSTED").contains(status))
                throw new BusinessException("状态无效");
            if("EXPIRED".equals(status)){
                sql+=" and p.stage in ('ACTIVE','PENDING') and p.expiresAt<=:now";
                args.put("now",now);
            }else{
                sql+=" and p.stage=:stage";
                args.put("stage",status);
                if(Set.of("ACTIVE","PENDING").contains(status)){
                    sql+=" and p.expiresAt>:now";
                    args.put("now",now);
                }
            }
        }
        if(q.length()>110)throw new BusinessException("检索条件过长");
        if(!q.isBlank()){
            args.put("q","%"+q.strip().replace("!","!!").replace("%","!%").replace("_","!_")+"%");
            sql+=" and (p.externalNo like :q escape '!' or p.agent like :q escape '!' or p.toolKey like :q escape '!'"+
                 " or p.applicant like :q escape '!' or p.resource like :q escape '!')";
        }
        var total=manager.createQuery("select count(p)"+sql,Long.class);
        var items=manager.createQuery("select p"+sql+" order by p.id desc",ScopedPermit.class);
        args.forEach(total::setParameter);
        args.forEach(items::setParameter);
        return new Grid(person.getUsername(),reviewer(person),page,total.getSingleResult(),
                items.setFirstResult(offset(page)).setMaxResults(20).getResultList().stream().map(p->ticket(p,person,now)).toList());
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public Report inspect(long id,int page){
        var item=row(id,false);
        long size=manager.createQuery("select count(x) from PermitCheck x where x.permitId=:id",Long.class)
            .setParameter("id",id).getSingleResult();
        var rows=manager.createQuery("from PermitCheck x where x.permitId=:id order by x.id desc",PermitCheck.class)
                .setParameter("id",id).setFirstResult(offset(page)).setMaxResults(20).getResultList();
        return new Report(ticket(item,session.get(),Instant.now()),rows,page,size);
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private String single(String raw){
        if(raw==null||raw.strip().isEmpty()||raw.codePoints().anyMatch(Character::isISOControl))
            throw new BusinessException("请填写单行原因，不允许控制字符");
        return raw.strip();
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private void log(ScopedPermit permit,String who,Instant now,String event,String outcome,
                     String reason,String key,String incoming){
        manager.persist(new PermitCheck(permit.getId(),key,who,now,event,reason,incoming,
                permit.getQuota()-permit.getConsumed(),outcome));
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public Ticket apply(Application request){
        var actor=session.get();
        if(!request.operation().equals("READ")&&(request.quota()!=1||request.minutes()>60))
            throw new BusinessException("写入和删除只允许单次授权且不超过 60 分钟");
        var now=Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
        String ref=request.externalNo().toUpperCase(Locale.ROOT);
        var present=manager.createQuery("from ScopedPermit p where p.applicant=:actor and p.externalNo=:ref",ScopedPermit.class)
            .setParameter("actor",actor.getUsername()).setParameter("ref",ref).setMaxResults(1).getResultList();
        if(!present.isEmpty())throw new ResponseStatusException(HttpStatus.CONFLICT,"申请编号已存在，请查看原申请");
        var permit=new ScopedPermit(actor.getUsername(),ref,request.agent(),request.toolKey(),request.releaseTag(),
            request.resource(),request.operation(),single(request.justification()),request.quota(),now,now.plusSeconds(60L*request.minutes()));
        manager.persist(permit);
        log(permit,actor.getUsername(),now,"APPLY","PENDING",permit.getJustification(),null,null);
        return ticket(permit,actor,now);
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public Ticket review(long id,Review body){
        var actor=session.get();
        var permit=row(id,true);
        Instant now=Instant.now();
        if(body.version()!=permit.getRevision())throw new ResponseStatusException(HttpStatus.CONFLICT,"单据已更新，请刷新核对");
        if(!ticket(permit,actor,now).allowed().contains(body.action()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"状态不允许该操作，或当前账号没有此操作权限");
        var destination=switch(body.action()){
            case "APPROVE" -> "ACTIVE";
            case "DECLINE" -> "DECLINED";
            case "REVOKE" -> "REVOKED";
            case "CANCEL" -> "CANCELLED";
            default -> throw new BusinessException("不支持的处理动作");
        };
        permit.move(destination);
        log(permit,actor.getUsername(),now,body.action(),destination,single(body.note()),null,null);
        manager.flush();
        return ticket(permit,actor,now);
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    private String difference(ScopedPermit p,Execution call,Instant now){
        String state=state(p,now);
        if(!"ACTIVE".equals(state))return state;
        if(!p.getAgent().equals(call.agent()))return "AGENT_MISMATCH";
        if(!p.getToolKey().equals(call.toolKey()))return "TOOL_MISMATCH";
        if(!p.getReleaseTag().equals(call.releaseTag()))return "VERSION_MISMATCH";
        if(!p.getResource().equals(call.resource()))return "RESOURCE_MISMATCH";
        if(!p.getOperation().equals(call.operation()))return "ACTION_MISMATCH";
        return null;
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public CheckResult check(long id,Execution call){
        var person=session.get();
        var item=row(id,true);
        if(!person.getUsername().equals(item.getApplicant()))throw notFound();
        var now=Instant.now();
        String key=call.sequenceNo().toUpperCase(Locale.ROOT);
        String value=String.join("|",call.agent(),call.toolKey(),call.releaseTag(),call.resource(),call.operation());
        var matches=manager.createQuery("from PermitCheck x where x.permitId=:id and x.sequenceNo=:key",PermitCheck.class)
             .setParameter("id",id).setParameter("key",key).setMaxResults(1).getResultList();
        if(!matches.isEmpty()){
            var former=matches.get(0);
            if(!value.equals(former.getCallScope()))throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "核验流水号已用于其他调用，不能复用");
            return new CheckResult("DENY","REPLAY",true,item.getQuota()-item.getConsumed(),now);
        }
        String reason=difference(item,call,now);
        if(reason==null){
            boolean remove="REMOVE".equals(call.operation());
            var baseline=scope.authorize(new ToolScopeAuthorizationService.Request(call.agent(),List.of(call.operation()),
                    List.of(item.getOperation()),"WRITE".equals(call.operation()),remove,false,true));
            if("DENY".equals(baseline.decision()))reason="POLICY_DENIED";
        }
        if(reason==null)item.use();
        String result=reason==null?"ALLOW":"DENY";
        String explanation=reason==null?"APPROVED_SCOPE":reason;
        int left=item.getQuota()-item.getConsumed();
        log(item,person.getUsername(),now,"CHECK",result,explanation,key,value);
        manager.flush();
        return new CheckResult(result,explanation,false,left,now);
    }
}
