package com.jyx.billing.controller;

import org.springframework.data.rest.webmvc.RepositoryRestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@RepositoryRestController
//@RequestMapping("/api/v1")
public class CustomerController {

    // wire in the repository

    // example of to start a course or an event
//    @PostMapping("/start/{id}")
    public ResponseEntity<Object> start(@PathVariable("id") Long id) {

        // logic steps
        // retrieve the event by the parameter id
        // if not found throw web.mvc.ResourceNotFoundException exception with gentle message / redirection / reset form
        // set its start time at client call time // or flag start == true
        // update entity back to DB
        // return response with success message


        // optional requirement: return HAL response back of the entity using PersistentEntityResourceAssembler as last param of the method
        // to check PersistentEntityResourceAssembler assembler
        // assembler.toResource(entity)
        return null;
    }
}
