package com.togogo.reggie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.togogo.reggie.common.CustomException;
import com.togogo.reggie.dto.DishDto;
import com.togogo.reggie.dto.SetmealDto;
import com.togogo.reggie.entity.Dish;
import com.togogo.reggie.entity.Setmeal;
import com.togogo.reggie.entity.SetmealDish;
import com.togogo.reggie.mapper.SetmealMapper;
import com.togogo.reggie.service.DishService;
import com.togogo.reggie.service.SetmealDishService;
import com.togogo.reggie.service.SetmealService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class SetmealServiceImpl extends ServiceImpl<SetmealMapper,Setmeal> implements SetmealService {

    @Autowired
    private SetmealDishService setmealDishService;
    @Autowired
    private DishService dishService;

    /**
     * 新增套餐，同时需要保存套餐和菜品的关联关系
     * @param setmealDto
     */
    @Transactional
    public void saveWithDish(SetmealDto setmealDto) {
        //保存套餐的基本信息，操作setmeal，执行insert操作
        this.save(setmealDto);

        List<SetmealDish> setmealDishes = setmealDto.getSetmealDishes();
        setmealDishes.stream().map((item) -> {
            item.setSetmealId(setmealDto.getId());
            return item;
        }).collect(Collectors.toList());

        //保存套餐和菜品的关联信息，操作setmeal_dish,执行insert操作
        setmealDishService.saveBatch(setmealDishes);
    }


    /**
     * 删除套餐，同时需要删除套餐和菜品的关联数据
     * @param ids
     */
    @Transactional
    public void removeWithDish(List<Long> ids) {
        //select count(*) from setmeal where id in (1,2,3) and status = 1
        //查询套餐状态，确定是否可用删除
        LambdaQueryWrapper<Setmeal> queryWrapper = new LambdaQueryWrapper();
        queryWrapper.in(Setmeal::getId,ids);
        queryWrapper.eq(Setmeal::getStatus,1);

        int count = this.count(queryWrapper);
        if(count > 0){
            //如果不能删除，抛出一个业务异常
            throw new CustomException("套餐正在售卖中，不能删除");
        }

        //如果可以删除，先删除套餐表中的数据---setmeal
        this.removeByIds(ids);

        //delete from setmeal_dish where setmeal_id in (1,2,3)
        LambdaQueryWrapper<SetmealDish> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.in(SetmealDish::getSetmealId,ids);
        //删除关系表中的数据----setmeal_dish
        setmealDishService.remove(lambdaQueryWrapper);
    }


    @Override
    public boolean updateStatusByIds(List<Long> ids, Integer status) {
        if (status == 1){
            LambdaUpdateWrapper<SetmealDish> wrapper = new LambdaUpdateWrapper<>();
            wrapper.in(SetmealDish::getSetmealId,ids);
            List<SetmealDish> list = setmealDishService.list(wrapper);
            ArrayList<Long> dishIds = new ArrayList<>();
            for (SetmealDish setmealDish : list) {
                Long dishId = setmealDish.getDishId();
                dishIds.add(dishId);
            }
            LambdaQueryWrapper<Dish> dwrapper = new LambdaQueryWrapper<>();
            dwrapper.in(Dish::getId,dishIds).eq(Dish::getStatus,0);
            int count = dishService.count(dwrapper);
            if (count > 0){
                throw new CustomException("当前套餐存在已停售的菜品，无法启售！");
            }

        }


        LambdaUpdateWrapper<Setmeal> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(Setmeal::getId,ids).set(Setmeal::getStatus,status);
        boolean update = this.update(wrapper);
        return update;
    }

    /**
     * 修改套餐，同时更新套餐和菜品的关联数据
     * @param setmealDto
     */
    @Override
    @Transactional
    public void updateWithDish(SetmealDto setmealDto) {
        //更新套餐的基本信息，操作setmeal，执行update操作
        this.updateById(setmealDto);

        //清理当前套餐旧的菜品关联数据---setmeal_dish表的delete操作
        LambdaQueryWrapper<SetmealDish> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SetmealDish::getSetmealId, setmealDto.getId());
        setmealDishService.remove(queryWrapper);

        //插入当前提交过来的菜品关联数据---setmeal_dish表的insert操作
        List<SetmealDish> setmealDishes = setmealDto.getSetmealDishes();
        if (setmealDishes != null && !setmealDishes.isEmpty()) {
            setmealDishes.forEach((item) -> {
                item.setId(null);
                item.setSetmealId(setmealDto.getId());
            });
            setmealDishService.saveBatch(setmealDishes);
        }
    }

    /**
     * 根据套餐id查询套餐内的菜品列表（含份数）
     * @param setmealId
     * @return
     */
    @Override
    public List<DishDto> getDishListBySetmealId(Long setmealId) {
        //查询套餐和菜品的关联数据
        LambdaQueryWrapper<SetmealDish> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SetmealDish::getSetmealId, setmealId);
        queryWrapper.orderByAsc(SetmealDish::getSort);
        List<SetmealDish> setmealDishes = setmealDishService.list(queryWrapper);

        //组装菜品数据（含份数copies）
        return setmealDishes.stream().map((sd) -> {
            DishDto dishDto = new DishDto();
            if (sd.getDishId() != null) {
                Dish dish = dishService.getById(sd.getDishId());
                if (dish != null) {
                    BeanUtils.copyProperties(dish, dishDto);
                }
            }
            //菜品已不存在时使用冗余字段兜底
            if (dishDto.getName() == null) {
                dishDto.setName(sd.getName());
                dishDto.setPrice(sd.getPrice());
            }
            dishDto.setCopies(sd.getCopies());
            return dishDto;
        }).collect(Collectors.toList());
    }
}
