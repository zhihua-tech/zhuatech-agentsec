/* Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ */
package cn.zhuatech.agentsec.model;

import jakarta.persistence.*;
import java.time.Instant;

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
@Entity
@Table(name="agentsec_tool_permit",
    indexes={@Index(name="idx_permit_owner",columnList="applicant,id"),@Index(name="idx_permit_stage",columnList="stage,expires_at")},
    uniqueConstraints=@UniqueConstraint(name="uk_permit_client",columnNames={"applicant","external_no"}))
public class ScopedPermit {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,length=50) private String applicant;
    @Column(name="external_no",nullable=false,length=64) private String externalNo;
    @Column(nullable=false,length=50) private String agent;
    @Column(name="tool_key",nullable=false,length=64) private String toolKey;
    @Column(nullable=false,length=40) private String releaseTag;
    @Column(nullable=false,length=120) private String resource;
    @Column(nullable=false,length=12) private String operation;
    @Column(nullable=false,length=200) private String justification;
    @Column(name="submitted_at",nullable=false) private Instant submittedAt;
    @Column(name="expires_at",nullable=false) private Instant expiresAt;
    @Column(nullable=false,length=16) private String stage;
    @Column(nullable=false) private int quota;
    @Column(nullable=false) private int consumed;
    @Version private long revision;

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    protected ScopedPermit(){}
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public ScopedPermit(String login,String ticket,String agent,String tool,String version,String target,
                       String verb,String note,int credits,Instant now,Instant endsAt){
        applicant=login;
        externalNo=ticket;
        this.agent=agent;
        toolKey=tool;
        this.releaseTag=version;
        resource=target;
        operation=verb;
        justification=note;
        quota=credits;
        submittedAt=now;
        expiresAt=endsAt;
        stage="PENDING";
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public void move(String state){stage=state;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public void use(){
        if(++consumed==quota)stage="EXHAUSTED";
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public Long getId(){return id;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public String getApplicant(){return applicant;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public String getExternalNo(){return externalNo;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public String getAgent(){return agent;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public String getToolKey(){return toolKey;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public String getReleaseTag(){return releaseTag;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public String getResource(){return resource;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public String getOperation(){return operation;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public String getJustification(){return justification;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public Instant getSubmittedAt(){return submittedAt;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public Instant getExpiresAt(){return expiresAt;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public String getStage(){return stage;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public int getQuota(){return quota;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public int getConsumed(){return consumed;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public long getRevision(){return revision;}
}
