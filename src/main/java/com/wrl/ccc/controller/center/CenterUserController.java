package com.wrl.ccc.controller.center;

import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.wrl.ccc.api.Result;
import com.wrl.ccc.api.bo.center.CenterUserBO;
import com.wrl.ccc.api.vo.UsersVO;
import com.wrl.ccc.controller.BaseController;
import com.wrl.ccc.core.Const;
import com.wrl.ccc.core.FileUpload;
import com.wrl.ccc.core.utils.CookieUtils;
import com.wrl.ccc.repo.pojo.Users;
import com.wrl.ccc.service.center.CenterUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.Map;

/**
 * 用户中心/用户信息
 */
@RestController
@RequestMapping("userInfo")
public class CenterUserController extends BaseController {

    @Autowired
    private CenterUserService centerUserService;
    @Autowired
    private FileUpload fileUpload;

    /**
     * 修改用户信息
     *
     * @param userId       用户id
     * @param centerUserBO
     * @param result
     */
    @PostMapping("update")
    public Result update(HttpServletRequest request,
                         HttpServletResponse response,
                         @RequestParam String userId,
                         @RequestBody @Valid CenterUserBO centerUserBO,
                         BindingResult result) {
        if (result.hasErrors()) {
            Map<String, String> errors = getErrors(result);
            return Result.errorMap(errors);
        }
        Result resp = centerUserService.updateUserInfo(userId, centerUserBO);
        //重置token
        UsersVO usersVO = setTokenUser((Users) resp.getData());
        CookieUtils.setCookie(request, response, "user",
                JSONUtil.toJsonStr(usersVO), true);

        return Result.ok();
    }

    /**
     * 用户头像修改
     *
     * @param userId 用户id
     * @param file   用户头像
     */
    @PostMapping("uploadFace")
    public Result uploadFace(HttpServletRequest request,
                             HttpServletResponse response,
                             @RequestParam String userId,
                             MultipartFile file) {
        if (file == null) {
            return Result.errorMsg("文件不能为空");
        }
        String fileName = file.getOriginalFilename();
        if (StringUtils.isBlank(fileName)) {
            return Result.errorMsg("文件名字不能为空");
        }

        //拿到新的文件名
        String newFileName = getNewFileName(fileName, userId);
        if (ERROR_IMG_FILE.equals(newFileName)) {
            return Result.errorMsg(ERROR_IMG_FILE);
        }

        //（1） 本地的完整的文件路径： 本地路径+用户id文件夹+新的文件名
        String finalFilePath = Const.imageUserFaceLocation
                + File.separator + userId       //在路径上为每一个用户增加userId，用于区分不同的用户上传
                + File.separator + newFileName;
        //开始上传文件
        uploadFileInfo(file, finalFilePath);

        //（2） web服务用来访问头像文件的真实地址： web服务地址+用户id文件夹+新的文件名
        String imageServerUrl = Const.imageServerUrl
                + File.separator + userId
                + File.separator + newFileName;
        //由于浏览器可能存在缓存，所以这里要添加一个时间戳
        imageServerUrl += "?t=" + DateUtil.format(new Date(), Const.DATE_PATTERN);
        Result resp = centerUserService.updateUserFace(userId, imageServerUrl);
        //重置token
        UsersVO usersVO = setTokenUser((Users) resp.getData());
        //设置cookie
        CookieUtils.setCookie(request, response, "user",
                JSONUtil.toJsonStr(usersVO), true);
        return Result.ok();
    }

    /**
     * 拿到一个新的图片文件名字
     *
     * @param fileName
     * @param userId
     * @return
     */
    private String getNewFileName(String fileName, String userId) {
        //开始组装完整的文件路径。
        //1.分割文件名
        String[] fileNameArr = fileName.split("\\.");
        //2.拿到后缀
        String suffix = fileNameArr[fileNameArr.length - 1];
        //验证图片后缀
        if (!validSuffix(suffix)) {
            return ERROR_IMG_FILE;
        }
        //3.组装文件名格式： face-{userId}.jpg。覆盖式文件名，
        return "face-" + userId + "." + suffix;
    }

    private boolean validSuffix(String suffix) {
        return "jpg".equalsIgnoreCase(suffix)
                || "jpeg".equalsIgnoreCase(suffix)
                || "png".equalsIgnoreCase(suffix);
    }


    /**
     * 上传文件
     *
     * @param file
     * @param finalFilePath
     */
    private void uploadFileInfo(MultipartFile file, String finalFilePath) {
        File outFile = new File(finalFilePath);
        //判断路径是否存在
        if (outFile.getParent() != null) {
            //创建文件夹，递归生成
            outFile.getParentFile().mkdirs();
        }
        try (FileOutputStream fileOutputStream = new FileOutputStream(outFile);
             InputStream inputStream = file.getInputStream()) {
//             IOUtils.copy(inputStream, fileOutputStream);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 修改用户密码
     *
     * @param userId      用户id
     * @param oldPassword 用户旧密码
     * @param newPassword 用户新密码
     * @return
     */
    @PostMapping("updatePassword")
    public Result updatePassword(@RequestParam String userId,
                                 @RequestParam String oldPassword,
                                 @RequestParam String newPassword) {
        Boolean status = centerUserService.updateUserPassword(userId, oldPassword, newPassword);
        if (status) {
            return Result.ok();
        }
        return Result.errorMsg("修改失败");
    }
}
