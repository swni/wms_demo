package com.shendu.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shendu.wms.common.Result;
import com.shendu.wms.entity.Repository;
import com.shendu.wms.service.RepositoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;


@RestController
@RequestMapping("/api/repository")
//@Api(tags = "物理仓库管理")
public class RepositoryController {

    @Autowired
    private RepositoryService repositoryService;

    //@ApiOperation("分页查询仓库")
    @GetMapping("/page")
    public Result<IPage<Repository>> getPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            Repository queryEntity) {
        Page<Repository> page = new Page<>(pageNum, pageSize);
        return Result.success(repositoryService.selectRepositoryPage(page, queryEntity));
    }

    //@ApiOperation("查询所有仓库")
    @GetMapping("/all")
    public Result<Iterable<Repository>> getAll() {
        return Result.success(repositoryService.list());
    }

    //@ApiOperation("根据ID查询")
    @GetMapping("/{id}")
    public Result<Repository> getById(@PathVariable Integer id) {
        return Result.success(repositoryService.getById(id));
    }

    //@ApiOperation("根据编码查询")
    @GetMapping("/code/{code}")
    public Result<Repository> getByCode(@PathVariable String code) {
        return Result.success(repositoryService.getByCode(code));
    }

    //@ApiOperation("新增仓库")
    @PostMapping
    public Result<Boolean> add(@Valid @RequestBody Repository repository) {
        return Result.success(repositoryService.saveRepository(repository));
    }

    //@ApiOperation("更新仓库")
    @PutMapping
    public Result<Boolean> update(@Valid @RequestBody Repository repository) {
        return Result.success(repositoryService.updateRepository(repository));
    }

    //@ApiOperation("删除仓库")
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Integer id) {
        return Result.success(repositoryService.removeRepositoryById(id));
    }

    //@ApiOperation("检查逻辑仓库是否被用作默认仓库")
    @GetMapping("/check-default/{logicRepoId}")
    public Result<Boolean> checkDefault(@PathVariable Integer logicRepoId) {
        return Result.success(repositoryService.isUsedAsDefault(logicRepoId));
    }
}
