package com.cloudcontrol.nexus.modules.terminal.service.impl;

import com.cloudcontrol.nexus.common.exception.BusinessException;
import com.cloudcontrol.nexus.modules.terminal.entity.TerminalGroup;
import com.cloudcontrol.nexus.modules.terminal.repository.TerminalGroupRepository;
import com.cloudcontrol.nexus.modules.terminal.service.TerminalGroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 终端组服务实现类
 *
 * @author CloudControl
 */
@Service
public class TerminalGroupServiceImpl implements TerminalGroupService {

    @Autowired
    private TerminalGroupRepository terminalGroupRepository;

    @Override
    @Transactional
    public TerminalGroup createGroup(TerminalGroup group) {
        if (existsByName(group.getName())) {
            throw new BusinessException(400, "终端组名称已存在");
        }

        if (group.getEnabled() == null) {
            group.setEnabled(true);
        }

        return terminalGroupRepository.save(group);
    }

    @Override
    @Transactional
    public TerminalGroup updateGroup(Long id, TerminalGroup group) {
        TerminalGroup existing = findById(id)
                .orElseThrow(() -> new BusinessException(404, "终端组不存在"));

        // 检查名称是否被其他组使用
        if (!existing.getName().equals(group.getName()) && existsByName(group.getName())) {
            throw new BusinessException(400, "终端组名称已存在");
        }

        existing.setName(group.getName());
        existing.setDescription(group.getDescription());
        existing.setSortOrder(group.getSortOrder());
        existing.setEnabled(group.getEnabled());

        return terminalGroupRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteGroup(Long id) {
        if (!terminalGroupRepository.existsById(id)) {
            throw new BusinessException(404, "终端组不存在");
        }
        terminalGroupRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TerminalGroup> findById(Long id) {
        return terminalGroupRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TerminalGroup> findByName(String name) {
        return terminalGroupRepository.findByName(name);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TerminalGroup> findAllGroups() {
        return terminalGroupRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TerminalGroup> findGroupsByPage(Pageable pageable) {
        return terminalGroupRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TerminalGroup> findRootGroups() {
        return terminalGroupRepository.findRootGroups();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TerminalGroup> findByParentId(Long parentId) {
        return terminalGroupRepository.findByParentId(parentId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByName(String name) {
        return terminalGroupRepository.existsByName(name);
    }
}

