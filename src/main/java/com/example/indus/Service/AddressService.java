
package com.example.indus.Service;

import com.example.indus.Entity.Address;
import com.example.indus.Repository.AddressRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddressService {

    @Autowired
    private AddressRepository addressRepository;

    // Save Address
    public Address saveAddress(Address address) {
        return addressRepository.save(address);
    }

    // Get All Addresses
    public List<Address> getAllAddresses() {
        return addressRepository.findAll();
    }
    // Get Addresses By User ID
    public List<Address> getAddressesByUserId(Long userId) {
        return addressRepository.findByUserId(userId);
    }

    // Get Address By ID
    public Address getAddressById(Long id) {
        return addressRepository.findById(id).orElse(null);
    }

    // Update Address
    public Address updateAddress(Long id, Address newAddress) {

        Address existingAddress = addressRepository.findById(id).orElse(null);

        if (existingAddress == null) {
            return null;
        }

        existingAddress.setFullName(newAddress.getFullName());
        existingAddress.setMobileNumber(newAddress.getMobileNumber());
        existingAddress.setHouseNumber(newAddress.getHouseNumber());
        existingAddress.setStreet(newAddress.getStreet());
        existingAddress.setCity(newAddress.getCity());
        existingAddress.setState(newAddress.getState());
        existingAddress.setPincode(newAddress.getPincode());
        existingAddress.setAddressType(newAddress.getAddressType());

        return addressRepository.save(existingAddress);
    }

    // Delete Address
    public void deleteAddress(Long id) {
        addressRepository.deleteById(id);
    }
}
