package com.theo.cn.petdictionary.manager;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.ObjectMetadata;
import com.theo.cn.petdictionary.common.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.InputStream;

@Slf4j
@Component
public class OssManager {

    @Value("${aliyun.oss.endpoint}")
    private String endpoint;

    @Value("${aliyun.oss.access-key-id}")
    private String accessKeyId;

    @Value("${aliyun.oss.access-key-secret}")
    private String accessKeySecret;

    @Value("${aliyun.oss.bucket-name}")
    private String bucketName;

    /**
     * 上传文件到阿里云OSS
     *
     * @param objectName  OSS中的对象名称（含路径），如 "animal/uuid.png"
     * @param inputStream 文件输入流
     * @param contentType 文件MIME类型
     * @return 文件的公网访问URL
     */
    public String upload(String objectName, InputStream inputStream, String contentType) {
        OSS ossClient = null;
        try {
            ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);

            ObjectMetadata metadata = new ObjectMetadata();
            if (contentType != null) {
                metadata.setContentType(contentType);
            }

            ossClient.putObject(bucketName, objectName, inputStream, metadata);

            // 拼接公网访问URL
            String url = "https://" + bucketName + "." + endpoint + "/" + objectName;
            log.info("文件上传OSS成功，访问地址: {}", url);
            return url;
        } catch (Exception e) {
            log.error("上传文件到OSS失败", e);
            throw new BusinessException("上传文件到OSS失败: " + e.getMessage());
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }
}
