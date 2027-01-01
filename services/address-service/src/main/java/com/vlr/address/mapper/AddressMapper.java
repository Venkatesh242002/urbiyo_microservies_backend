package com.vlr.address.mapper;

import com.vlr.address.model.Address;
import com.vlr.payload.request.CustomerAddressRequest;
import com.vlr.payload.request.VendorAddressRequest;
import com.vlr.payload.response.CustomerAddressResponse;
import com.vlr.payload.response.VendorAddressResponse;
import org.springframework.stereotype.Component;

@Component
public class AddressMapper {

    // Customer request -> Address entity
    public Address toCustomerEntity(
            CustomerAddressRequest request,
            String ownerId
    ) {
        Address address = new Address();

        address.setOwnerId(ownerId);
        address.setOwnerType(request.ownerType());
        address.setFullName(request.fullName());
        address.setMobile(request.mobile());

        address.setAddressLine1(request.addressLine1());
        address.setAddressLine2(request.addressLine2());
        address.setLandmark(request.landmark());

        address.setCity(request.city());
        address.setDistrict(request.district());
        address.setState(request.state());
        address.setPostalCode(request.postalCode());
        address.setCountry(request.country());

        address.setLatitude(request.latitude());
        address.setLongitude(request.longitude());
        address.setLabel(request.label());

        return address;
    }

    // Vendor request -> Address entity
    public Address toVendorEntity(
            VendorAddressRequest request,
            String ownerId
    ) {
        Address address = new Address();

        address.setOwnerId(ownerId);
        address.setOwnerType(request.ownerType());

        address.setAddressLine1(request.addressLine1());
        address.setAddressLine2(request.addressLine2());
        address.setLandmark(request.landmark());

        address.setCity(request.city());
        address.setDistrict(request.district());
        address.setState(request.state());
        address.setPostalCode(request.postalCode());
        address.setCountry(request.country());

        address.setLatitude(request.latitude());
        address.setLongitude(request.longitude());
        address.setLabel(request.label());

        return address;
    }

    // Update customer address
    public void updateCustomerEntity(
            Address address,
            CustomerAddressRequest request
    ) {
        if (request.fullName() != null) {
            address.setFullName(request.fullName());
        }

        if (request.mobile() != null) {
            address.setMobile(request.mobile());
        }

        if (request.addressLine1() != null) {
            address.setAddressLine1(request.addressLine1());
        }

        if (request.addressLine2() != null) {
            address.setAddressLine2(request.addressLine2());
        }

        if (request.landmark() != null) {
            address.setLandmark(request.landmark());
        }

        if (request.city() != null) {
            address.setCity(request.city());
        }

        if (request.district() != null) {
            address.setDistrict(request.district());
        }

        if (request.state() != null) {
            address.setState(request.state());
        }

        if (request.postalCode() != null) {
            address.setPostalCode(request.postalCode());
        }

        if (request.country() != null) {
            address.setCountry(request.country());
        }

        if (request.latitude() != null) {
            address.setLatitude(request.latitude());
        }

        if (request.longitude() != null) {
            address.setLongitude(request.longitude());
        }

        if (request.label() != null) {
            address.setLabel(request.label());
        }
    }

    // Replace vendor address fields
    public void updateVendorEntity(
            Address address,
            VendorAddressRequest request
    ) {
        address.setOwnerType(request.ownerType());

        address.setAddressLine1(request.addressLine1());
        address.setAddressLine2(request.addressLine2());
        address.setLandmark(request.landmark());

        address.setCity(request.city());
        address.setDistrict(request.district());
        address.setState(request.state());
        address.setPostalCode(request.postalCode());
        address.setCountry(request.country());

        address.setLatitude(request.latitude());
        address.setLongitude(request.longitude());
        address.setLabel(request.label());
    }

    // Address entity -> Customer response
    public CustomerAddressResponse toCustomerResponse(Address address) {
        return new CustomerAddressResponse(
                address.getId(),
                address.getOwnerType(),
                address.getFullName(),
                address.getMobile(),
                address.getAddressLine1(),
                address.getAddressLine2(),
                address.getLandmark(),
                address.getCity(),
                address.getDistrict(),
                address.getState(),
                address.getPostalCode(),
                address.getCountry(),
                address.getLatitude(),
                address.getLongitude(),
                address.getLabel(),
                address.isDefaultAddress(),
                address.getCreatedAt(),
                address.getUpdatedAt()
        );
    }

    // Address entity -> Vendor response
    public VendorAddressResponse toVendorResponse(Address address) {
        return new VendorAddressResponse(
                address.getId(),
                address.getOwnerType(),
                address.getAddressLine1(),
                address.getAddressLine2(),
                address.getLandmark(),
                address.getCity(),
                address.getDistrict(),
                address.getState(),
                address.getPostalCode(),
                address.getCountry(),
                address.getLatitude(),
                address.getLongitude(),
                address.getLabel(),
                address.getCreatedAt(),
                address.getUpdatedAt()
        );
    }
}