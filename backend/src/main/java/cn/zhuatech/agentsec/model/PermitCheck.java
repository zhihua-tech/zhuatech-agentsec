/* Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ */
package cn.zhuatech.agentsec.model;

import jakarta.persistence.*;
import java.time.Instant;

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
@Entity
@Table(name="agentsec_permit_check",uniqueConstraints=@UniqueConstraint(name="uk_permit_action",
    columnNames={"permit_id","sequence_no"}),indexes=@Index(name="idx_permit_time",columnList="permit_id,id"))
public class PermitCheck {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="permit_id",nullable=false) private Long permitId;
    @Column(name="sequence_no",length=64) private String sequenceNo;
    @Column(length=40,nullable=false) private String actor;
    @Column(name="logged_at",nullable=false) private Instant loggedAt;
    @Column(length=18,nullable=false) private String action;
    @Column(length=200,nullable=false) private String message;
    @Column(name="call_scope",length=340) private String callScope;
    @Column(nullable=false) private int remaining;
    @Column(length=18,nullable=false) private String outcome;
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    protected PermitCheck(){}
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public PermitCheck(Long permitId,String sequenceNo,String actor,Instant loggedAt,String action,String message,String callScope,int remaining,String outcome){
        this.permitId=permitId;
        this.sequenceNo=sequenceNo;
        this.actor=actor;
        this.loggedAt=loggedAt;
        this.action=action;
        this.message=message;
        this.callScope=callScope;
        this.remaining=remaining;
        this.outcome=outcome;
    }

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public Long getId(){return id;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public Long getPermitId(){return permitId;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public String getSequenceNo(){return sequenceNo;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public String getActor(){return actor;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public Instant getLoggedAt(){return loggedAt;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public String getAction(){return action;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public String getMessage(){return message;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public String getCallScope(){return callScope;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public int getRemaining(){return remaining;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public String getOutcome(){return outcome;}
}
