package com.example.service;

import com.example.entity.Product;
import com.example.mapper.ProductMapper;
import com.example.utils.OssUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private OssUtil ossUtil;

    public List<Product> getAllProducts() {
        return productMapper.findAll();
    }

    /**
     * 上传商品
     * 
     * @param name 商品名称
     * @param file 商品图片
     * @return 创建的商品对象
     */
    public Product uploadProduct(String name, MultipartFile file) throws Exception {
        // 1. 上传图片到OSS，获取URL
        String imageUrl = ossUtil.uploadFile(file);

        // 2. 创建商品对象
        Product product = new Product();
        product.setName(name);
        product.setImageUrl(imageUrl);
        product.setCreateTime(LocalDateTime.now());

        // 3. 保存到数据库
        productMapper.insert(product);

        return product;
    }
}
