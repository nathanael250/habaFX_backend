package org.haba.habafx.repositories;

import org.haba.habafx.entities.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Integer> {

    List<MenuItem> findByParentIsNullAndIsActiveTrueOrderByOrderIndex();

    List<MenuItem> findByParentIdAndIsActiveTrueOrderByOrderIndex(Integer parentId);

    List<MenuItem> findByModuleAndIsActiveTrueOrderByOrderIndex(String module);

    List<MenuItem> findByIsActiveTrueOrderByOrderIndex();
}








