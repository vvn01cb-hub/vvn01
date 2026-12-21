package com.scamtruth.safety;

import java.util.List;
import org.springframework.stereotype.Service;
@Service public class SafetyGateway {
 public SafetyGatewayResult create(String riskLevel){boolean e="HIGH".equals(riskLevel)||"CRITICAL".equals(riskLevel);return new SafetyGatewayResult(e?"HUMAN_ASSIST_RECOMMENDED":"SELF_VERIFY_FIRST","165 全民防騙網","165","https://165.npa.gov.tw/","請由使用者自行確認後前往官方管道；系統不會自動報案或檢舉。",e?List.of("諮詢","檢舉","報案"):List.of("諮詢"));}
 public record SafetyGatewayResult(String status,String service,String phone,String officialUrl,String note,List<String> availableActions){}
}
