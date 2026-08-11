package com.logistics.qa.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.qa.entity.KnowledgeBase;
import com.logistics.qa.mapper.KnowledgeBaseMapper;
import com.logistics.qa.service.KnowledgeBaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class KnowledgeBaseServiceImpl implements KnowledgeBaseService {

    @Autowired
    private KnowledgeBaseMapper knowledgeBaseMapper;

    @Override
    public Page<KnowledgeBase> getList(int page, int size, String category) {
        Page<KnowledgeBase> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<KnowledgeBase> wrapper = new LambdaQueryWrapper<>();

        if (category != null && !category.isEmpty()) {
            wrapper.eq(KnowledgeBase::getCategory, category);
        }
        wrapper.orderByDesc(KnowledgeBase::getUpdateTime);

        return knowledgeBaseMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public KnowledgeBase getById(Long id) {
        return knowledgeBaseMapper.selectById(id);
    }

    @Override
    public KnowledgeBase create(KnowledgeBase knowledgeBase) {
        knowledgeBase.setUpdateTime(LocalDateTime.now());
        knowledgeBaseMapper.insert(knowledgeBase);
        return knowledgeBase;
    }

    @Override
    public KnowledgeBase update(KnowledgeBase knowledgeBase) {
        knowledgeBase.setUpdateTime(LocalDateTime.now());
        knowledgeBaseMapper.updateById(knowledgeBase);
        return knowledgeBase;
    }

    @Override
    public boolean delete(Long id) {
        return knowledgeBaseMapper.deleteById(id) > 0;
    }

    @Override
    public List<KnowledgeBase> searchByTitle(String keyword) {
        LambdaQueryWrapper<KnowledgeBase> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(KnowledgeBase::getTitle, keyword)
                .or()
                .like(KnowledgeBase::getContent, keyword)
                .orderByDesc(KnowledgeBase::getUpdateTime);
        return knowledgeBaseMapper.selectList(wrapper);
    }
}
