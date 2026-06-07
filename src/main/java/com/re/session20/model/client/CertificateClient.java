package com.re.session20.model.client;


import com.re.session20.model.dto.request.CertificateRequest;
import com.re.session20.model.dto.request.CertificateResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "certificateClient", url = "https://66509f40ec9b4a4a6032d164.mockapi.io/api/v1")
public interface CertificateClient {

    @PostMapping("/certificates")
    CertificateResponse issueCertificate(@RequestBody CertificateRequest request);
}