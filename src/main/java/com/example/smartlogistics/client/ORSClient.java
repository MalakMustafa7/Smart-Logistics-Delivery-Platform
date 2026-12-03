package com.example.smartlogistics.client;

import com.example.smartlogistics.dto.ORSRequest;
import com.example.smartlogistics.dto.ORSResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;


@FeignClient(name = "ors-client",url = "${app.ors.base-url}")
public interface ORSClient {
    @PostMapping("/v2/directions/driving-car")
    ORSResponse calculateDistance(@RequestHeader("Authorization") String apiKey,
                                  @RequestBody ORSRequest request);
}
