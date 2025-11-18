package com.example.controller;

import com.example.common.Result;
import com.example.entity.Product;
import com.example.entity.User;
import com.example.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/product")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/list")
    public Result<List<Product>> list(HttpSession session) {
        // 检查是否登录
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }

        List<Product> products = productService.getAllProducts();
        return Result.success(products);
    }

    /**
     * 上传商品
     * 
     * @param name    商品名称
     * @param file    商品图片文件
     * @param session 会话
     * @return 上传结果
     */
    @PostMapping("/upload")
    public Result<Product> upload(
            @RequestParam("name") String name,
            @RequestParam("file") MultipartFile file,
            HttpSession session) {

        // 检查是否登录
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.error("请先登录");
        }

        // 参数校验
        if (name == null || name.trim().isEmpty()) {
            return Result.error("商品名称不能为空");
        }

        if (file == null || file.isEmpty()) {
            return Result.error("请选择要上传的图片");
        }

        // 验证文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Result.error("只能上传图片文件");
        }

        // 验证文件大小 (限制5MB)
        if (file.getSize() > 5 * 1024 * 1024) {
            return Result.error("图片大小不能超过5MB");
        }

        try {
            // 调用Service上传商品
            Product product = productService.uploadProduct(name, file);
            return Result.success(product);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("上传失败: " + e.getMessage());
        }
    }
}
