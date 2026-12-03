package com.example.smartlogistics.mapper;

import com.example.smartlogistics.domain.AddressSnapshot;
import com.example.smartlogistics.dto.AddressRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AddressMapper {
    AddressSnapshot toSnapshot(AddressRequest request);

    AddressRequest toRequest(AddressSnapshot snapshot);
}
