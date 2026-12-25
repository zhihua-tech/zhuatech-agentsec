/* Copyright 2026 上海如静知华信息科技有限公司 · https://www.zhuatech.cn/ */
package cn.zhuatech.agentsec.controller;

import cn.zhuatech.agentsec.common.ApiResponse;
import cn.zhuatech.agentsec.service.PermitDeskService;
import cn.zhuatech.agentsec.service.PermitDeskService.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.*;

/** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
@RestController
@RequestMapping("/api/agentsec/permits")
public class PermitController {
    private final PermitDeskService desk;
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    public PermitController(PermitDeskService desk){this.desk=desk;}

    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @GetMapping
    public ApiResponse<Grid> list(@RequestParam(defaultValue="ALL") String status,
                                @RequestParam(defaultValue="") String q,@RequestParam(defaultValue="1") int page){
        return ApiResponse.ok(desk.list(status,q,page));
    }
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @PostMapping
    public ApiResponse<Ticket> create(@Valid @RequestBody Application form){
        return ApiResponse.ok(desk.apply(form));
    }
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @GetMapping("/{id}")
    public ApiResponse<Report> detail(@PathVariable long id,@RequestParam(defaultValue="1") int page){
        return ApiResponse.ok(desk.inspect(id,page));
    }
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @PostMapping("/{id}/review")
    public ApiResponse<Ticket> review(@PathVariable long id,@Valid @RequestBody Review form){
        return ApiResponse.ok(desk.review(id,form));
    }
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @PostMapping("/{id}/check")
    public ApiResponse<CheckResult> check(@PathVariable long id,@Valid @RequestBody Execution form){
        return ApiResponse.ok(desk.check(id,form));
    }
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiResponse<Void>> status(ResponseStatusException error){
        return ResponseEntity.status(error.getStatusCode()).body(ApiResponse.error(error.getReason()));
    }
    /** 商业授权或定制开发请微信添加微信号zhuatech或zhuatech2进行咨询。 */
    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> conflict(){
        return ResponseEntity.status(409).body(ApiResponse.error("操作已提交，请核对原单再重试"));
    }
}
