package com.example.utils;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.auth.CredentialsProviderFactory;
import com.aliyun.oss.common.auth.EnvironmentVariableCredentialsProvider;
import com.aliyuncs.exceptions.ClientException;
import com.example.config.OssConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@Component
public class OssUtil {

    @Autowired
    private OssConfig ossConfig;

    /**
     * 上传文件到阿里云OSS
     * 
     * @param file 上传的文件
     * @return 文件的访问URL
     */
    public String uploadFile(MultipartFile file) throws IOException, ClientException {
        // 获取文件原始名称
        String originalFilename = file.getOriginalFilename();

        // 生成唯一文件名，防止文件名冲突
        String fileName = generateFileName(originalFilename);

        // 获取文件输入流
        InputStream inputStream = file.getInputStream();

        // 从环境变量获取Access Key ID和Access Key Secret
        EnvironmentVariableCredentialsProvider credentialsProvider =
                CredentialsProviderFactory.newEnvironmentVariableCredentialsProvider();

        // 创建OSSClient实例
        OSS ossClient = new OSSClientBuilder().build(
                ossConfig.getEndpoint(),
                credentialsProvider);

        try {
            // 上传文件到OSS
            ossClient.putObject(
                    ossConfig.getBucketName(),
                    fileName,
                    inputStream);

            // 构造文件访问URL
            // 格式: https://bucket-name.endpoint/fileName
            String url = "https://" + ossConfig.getBucketName() + "."
                    + ossConfig.getEndpoint() + "/" + fileName;

            return url;
        } finally {
            // 关闭OSSClient
            if (ossClient != null) {
                ossClient.shutdown();
            }
            // 关闭输入流
            if (inputStream != null) {
                inputStream.close();
            }
        }
    }

    /**
     * 生成唯一文件名
     * 
     * @param originalFilename 原始文件名
     * @return 新文件名
     */
    private String generateFileName(String originalFilename) {
        // 获取文件扩展名
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        // 使用UUID生成唯一文件名
        String uuid = UUID.randomUUID().toString().replace("-", "");

        // 按日期分类存储: product/2024/11/18/uuid.jpg
        String datePath = java.time.LocalDate.now().toString().replace("-", "/");

        return "product/" + datePath + "/" + uuid + extension;
    }
}
