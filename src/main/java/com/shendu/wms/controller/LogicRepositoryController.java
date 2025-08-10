package com.shendu.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shendu.wms.common.Result;
import com.shendu.wms.entity.LogicRepository;
import com.shendu.wms.service.LogicRepositoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/logic-repository")
//@Api(tags = "逻辑仓库管理")
public class LogicRepositoryController {

    @Autowired
    private LogicRepositoryService logicRepositoryService;

//    //@ApiOperation("分页查询逻辑仓库")
    @GetMapping("/page")
    public Result<IPage<LogicRepository>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            LogicRepository queryEntity) {  // 直接使用Entity作为查询参数
        Page<LogicRepository> page = new Page<>(pageNum, pageSize);
        IPage<LogicRepository> resultPage = logicRepositoryService.selectPage(page, queryEntity);
        return Result.success(resultPage);
    }

//    //@ApiOperation("根据物理仓库ID查询逻辑仓库列表")
    @GetMapping("/by-repo/{repoId}")
    public Result<List<LogicRepository>> getByRepoId(@PathVariable Integer repoId) {
        return Result.success(logicRepositoryService.getByRepositoryId(repoId));
    }

    //@ApiOperation("根据ID查询逻辑仓库")
    @GetMapping("/{id}")
    public Result<LogicRepository> getById(@PathVariable Integer id) {
        return Result.success(logicRepositoryService.getById(id));
    }

    //@ApiOperation("新增逻辑仓库")
    @PostMapping
    public Result<Boolean> add(@Valid @RequestBody LogicRepository logicRepository) {
        return Result.success(logicRepositoryService.saveLogicRepository(logicRepository));
    }

    //@ApiOperation("更新逻辑仓库")
    @PutMapping
    public Result<Boolean> update(@Valid @RequestBody LogicRepository logicRepository) {
        return Result.success(logicRepositoryService.updateLogicRepository(logicRepository));
    }

    //@ApiOperation("删除逻辑仓库")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Integer id) {
        return Result.success(logicRepositoryService.removeLogicRepositoryById(id));
    }
}
