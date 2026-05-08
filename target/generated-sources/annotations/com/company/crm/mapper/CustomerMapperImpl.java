package com.company.crm.mapper;

import com.company.crm.dto.CustomerRequest;
import com.company.crm.dto.CustomerResponse;
import com.company.crm.entity.Customer;
import com.company.crm.entity.Employee;
import java.time.LocalDateTime;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-05-08T10:35:51+0500",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.8 (Oracle Corporation)"
)
@Component
public class CustomerMapperImpl implements CustomerMapper {

    @Override
    public Customer toEntity(CustomerRequest request) {
        if ( request == null ) {
            return null;
        }

        Customer customer = new Customer();

        customer.setFirstName( request.firstName() );
        customer.setLastName( request.lastName() );
        customer.setPassportSeries( request.passportSeries() );
        customer.setPassportNumber( request.passportNumber() );
        customer.setPinfl( request.pinfl() );
        customer.setAddress( request.address() );

        return customer;
    }

    @Override
    public CustomerResponse toResponse(Customer customer) {
        if ( customer == null ) {
            return null;
        }

        Long registeredById = null;
        Long id = null;
        String firstName = null;
        String lastName = null;
        String passportSeries = null;
        String passportNumber = null;
        String pinfl = null;
        String address = null;
        LocalDateTime registeredAt = null;
        Boolean archived = null;

        registeredById = customerRegisteredById( customer );
        id = customer.getId();
        firstName = customer.getFirstName();
        lastName = customer.getLastName();
        passportSeries = customer.getPassportSeries();
        passportNumber = customer.getPassportNumber();
        pinfl = customer.getPinfl();
        address = customer.getAddress();
        registeredAt = customer.getRegisteredAt();
        archived = customer.getArchived();

        String registeredByName = customer.getRegisteredBy().getFirstName() + " " + customer.getRegisteredBy().getLastName();

        CustomerResponse customerResponse = new CustomerResponse( id, firstName, lastName, passportSeries, passportNumber, pinfl, address, registeredAt, registeredById, registeredByName, archived );

        return customerResponse;
    }

    @Override
    public void updateEntity(CustomerRequest request, Customer customer) {
        if ( request == null ) {
            return;
        }

        customer.setFirstName( request.firstName() );
        customer.setLastName( request.lastName() );
        customer.setPassportSeries( request.passportSeries() );
        customer.setPassportNumber( request.passportNumber() );
        customer.setPinfl( request.pinfl() );
        customer.setAddress( request.address() );
    }

    private Long customerRegisteredById(Customer customer) {
        if ( customer == null ) {
            return null;
        }
        Employee registeredBy = customer.getRegisteredBy();
        if ( registeredBy == null ) {
            return null;
        }
        Long id = registeredBy.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
