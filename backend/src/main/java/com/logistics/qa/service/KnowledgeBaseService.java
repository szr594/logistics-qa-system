package com.logistics.qa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.logistics.qa.entity.KnowledgeBase;

import java.util.List;

public interface KnowledgeBaseService {

    Page<KnowledgeBase> getList(int page, int size, String category);

    KnowledgeBase getById(Long id);

    KnowledgeBase create(KnowledgeBase knowledgeBase);

    KnowledgeBase update(KnowledgeBase knowledgeBase);

    boolean delete(Long id);

    List<KnowledgeBase> searchByTitle(String keyword);
}
