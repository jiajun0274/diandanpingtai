package com.togogo.reggie.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.togogo.reggie.dto.DishDto;
import com.togogo.reggie.dto.SetmealDto;
import com.togogo.reggie.entity.Setmeal;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

public interface SetmealService extends IService<Setmeal> {

    /**
     * 新增套餐，同时需要保存套餐和菜品的关联关系
     * @param setmealDto
     */
    public void saveWithDish(SetmealDto setmealDto);

    /**
     * 删除套餐，同时需要删除套餐和菜品的关联数据
     * @param ids
     */
    public void removeWithDish(List<Long> ids);

    public boolean updateStatusByIds(List<Long> ids,Integer status);

    /**
     * 修改套餐，同时更新套餐和菜品的关联数据
     * @param setmealDto
     */
    public void updateWithDish(SetmealDto setmealDto);

    /**
     * 根据套餐id查询套餐内的菜品列表（含份数）
     * @param setmealId
     * @return
     */
    public List<DishDto> getDishListBySetmealId(Long setmealId);
}