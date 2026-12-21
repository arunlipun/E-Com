package com.ecom.cart_service.repository;

import com.ecom.cart_service.entity.Cart;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CartRepository extends CrudRepository <Cart,String>{

}
