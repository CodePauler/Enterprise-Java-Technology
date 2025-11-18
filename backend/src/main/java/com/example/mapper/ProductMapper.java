package com.example.mapper;

import com.example.entity.Product;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProductMapper {

    @Select("SELECT * FROM product ORDER BY create_time DESC")
    List<Product> findAll();

    @Insert("INSERT INTO product(name, image_url, create_time) VALUES(#{name}, #{imageUrl}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Product product);
}
