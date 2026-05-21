package com.seckill.product.service.impl;

import com.seckill.product.entity.Product;
import com.seckill.product.entity.SeckillLimit;
import com.seckill.product.mapper.ProductMapper;
import com.seckill.product.mapper.SeckillLimitMapper;
import com.seckill.product.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 商品服务实现类
 * 
 * <p>提供商品查询、秒杀、库存管理等核心业务功能</p>
 * 
 * @author seckill
 * @since 1.0.0
 */
@Service
public class ProductServiceImpl implements ProductService {

    /**
     * 单用户单商品最大购买次数
     */
    private static final int MAX_PURCHASE_COUNT = 1;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private SeckillLimitMapper seckillLimitMapper;

    /**
     * 获取所有秒杀商品列表
     *
     * @return 秒杀商品列表
     */
    @Override
    public List<Product> getSeckillProducts() {
        return productMapper.selectSeckillProducts();
    }

    /**
     * 根据ID获取商品信息
     *
     * @param id 商品ID
     * @return 商品信息，不存在则返回null
     */
    @Override
    public Product getById(Long id) {
        return productMapper.selectById(id);
    }

    /**
     * 预加载秒杀库存
     * 
     * <p>将秒杀库存重置为原始库存数量，用于测试或重新开始秒杀活动</p>
     *
     * @param productId 商品ID
     * @return true-成功，false-商品不存在
     */
    @Override
    public boolean prepareSeckillStock(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            return false;
        }
        return resetSeckillStock(productId);
    }

    /**
     * 重置秒杀库存
     * 
     * <p>将秒杀库存设置为原始库存数量</p>
     *
     * @param productId 商品ID
     * @return true-成功，false-失败
     */
    @Override
    public boolean resetSeckillStock(Long productId) {
        int updated = productMapper.resetSeckillStock(productId);
        return updated > 0;
    }

    /**
     * 执行秒杀操作
     * 
     * <p>核心秒杀逻辑，包含以下步骤：</p>
     * <ol>
     *   <li>检查商品是否存在且有库存</li>
     *   <li>检查用户是否超过限购数量</li>
     *   <li>扣减秒杀库存（使用乐观锁）</li>
     *   <li>记录用户购买记录</li>
     * </ol>
     *
     * @param userId 用户ID
     * @param productId 商品ID
     * @param ipAddress 用户IP地址
     * @return true-秒杀成功，false-秒杀失败
     */
    @Override
    @Transactional
    public boolean seckill(Long userId, Long productId, String ipAddress) {
        // 检查商品是否存在且有库存
        Product product = productMapper.selectById(productId);
        if (product == null || product.getSeckillStock() <= 0) {
            return false;
        }

        // 检查用户是否超过限购数量
        if (!checkLimit(userId, productId, ipAddress)) {
            return false;
        }

        // 扣减秒杀库存（乐观锁：stock > 0 时才更新）
        int updated = productMapper.decrementSeckillStock(productId);
        if (updated <= 0) {
            return false;
        }

        // 记录用户购买记录（用于限购控制）
        recordLimit(userId, productId, ipAddress);
        return true;
    }

    /**
     * 检查用户是否超过限购数量
     * 
     * <p>限购规则：</p>
     * <ul>
     *   <li>单用户单商品限购 {@value #MAX_PURCHASE_COUNT} 次</li>
     *   <li>单IP单商品限购 {@value #MAX_PURCHASE_COUNT} * 3 次</li>
     * </ul>
     *
     * @param userId 用户ID
     * @param productId 商品ID
     * @param ipAddress 用户IP地址
     * @return true-可以购买，false-超过限购
     */
    @Override
    public boolean checkLimit(Long userId, Long productId, String ipAddress) {
        // 检查用户购买次数
        SeckillLimit userLimit = seckillLimitMapper.selectByUserAndProduct(userId, productId);
        if (userLimit != null && userLimit.getPurchaseCount() >= MAX_PURCHASE_COUNT) {
            return false;
        }

        // 检查IP购买次数（防止同一IP多账号刷单）
        SeckillLimit ipLimit = seckillLimitMapper.selectByIpAndProduct(ipAddress, productId);
        if (ipLimit != null && ipLimit.getPurchaseCount() >= MAX_PURCHASE_COUNT * 3) {
            return false;
        }

        return true;
    }

    /**
     * 记录用户购买记录
     * 
     * <p>同时记录用户ID和IP地址的购买次数，用于限购控制</p>
     *
     * @param userId 用户ID
     * @param productId 商品ID
     * @param ipAddress 用户IP地址
     */
    @Transactional
    public void recordLimit(Long userId, Long productId, String ipAddress) {
        // 记录或更新用户购买次数
        SeckillLimit userLimit = seckillLimitMapper.selectByUserAndProduct(userId, productId);
        if (userLimit != null) {
            seckillLimitMapper.incrementPurchaseCount(userId, productId);
        } else {
            SeckillLimit newLimit = new SeckillLimit();
            newLimit.setUserId(userId);
            newLimit.setProductId(productId);
            newLimit.setPurchaseCount(1);
            seckillLimitMapper.insert(newLimit);
        }

        // 记录或更新IP购买次数
        SeckillLimit ipLimit = seckillLimitMapper.selectByIpAndProduct(ipAddress, productId);
        if (ipLimit != null) {
            seckillLimitMapper.incrementPurchaseCountByIp(ipAddress, productId);
        } else {
            SeckillLimit newIpLimit = new SeckillLimit();
            newIpLimit.setIpAddress(ipAddress);
            newIpLimit.setProductId(productId);
            newIpLimit.setPurchaseCount(1);
            seckillLimitMapper.insert(newIpLimit);
        }
    }
}
