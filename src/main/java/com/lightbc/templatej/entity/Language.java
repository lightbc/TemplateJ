package com.lightbc.templatej.entity;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.lightbc.templatej.annotation.Configuration;
import com.lightbc.templatej.annotation.Value;
import com.lightbc.templatej.reflection.Setter;
import com.lightbc.templatej.util.LanguageUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Configuration("application.properties")
public class Language extends Setter {

    private static Language ourInstance = new Language();

    public static Language getInstance() {
        return ourInstance;
    }

    private Language() {
    }

    public void init() {
        String display = LanguageUtil.getInstance().loadLanguage().getDisplayLanguage();
        init(this, display);
    }

    @Value("${language.add.title}")
    private String addTitle;
    @Value("${language.group.tip}")
    private String groupTip;
    @Value("${language.group.file.tip}")
    private String groupFileTip;
    @Value("${language.connect.test.tip}")
    private String connectTestTip;
    @Value("${language.db.name.title}")
    private String dbNameTitle;
    @Value("${language.driver.title}")
    private String driverTitle;
    @Value("${language.general.tip}")
    private String generalTip;
    @Value("${language.generator.all.tip}")
    private String generatorAllTip;
    @Value("${language.generator.close.tip}")
    private String generatorCloseTip;
    @Value("${language.generator.module.title}")
    private String generatorModuleTitle;
    @Value("${language.generator.package.title}")
    private String generatorPackageTitle;
    @Value("${language.generator.save.path.title}")
    private String generatorSavePathTitle;
    @Value("${language.generator.template.title}")
    private String generatorTemplateTitle;
    @Value("${language.host.title}")
    private String hostTitle;
    @Value("${language.connect.name.title}")
    private String connectNameTitle;
    @Value("${language.password.title}")
    private String passwordTitle;
    @Value("${language.port.title}")
    private String portTitle;
    @Value("${language.url.title}")
    private String urlTitle;
    @Value("${language.user.title}")
    private String userTitle;
    @Value("${language.add.source.tip}")
    private String addSourceTip;
    @Value("${language.refresh.tip}")
    private String refreshTip;
    @Value("${language.btn.apply.tip}")
    private String btnApplyTip;
    @Value("${language.btn.cancel.tip}")
    private String btnCancelTip;
    @Value("${language.btn.ok.tip}")
    private String btnOkTip;
    @Value("${language.db.type.title}")
    private String dbTypeTitle;
    @Value("${language.driver.path.title}")
    private String driverPathTitle;
    @Value("${language.edit.name.title}")
    private String editNameTitle;
    @Value("${language.export.path.title}")
    private String exportPathTitle;
    @Value("${language.name.title}")
    private String nameTitle;
    @Value("${language.search.placeholder.tip}")
    private String searchPlaceholderTip;
    @Value("${language.tab.database.tip}")
    private String tabDatabaseTip;
    @Value("${language.author.title}")
    private String authorTitle;
    @Value("${language.clean.cache.title}")
    private String cleanCacheTitle;
    @Value("${language.global.title}")
    private String globalTitle;
    @Value("${language.reset.title}")
    private String resetTitle;
    @Value("${language.version.title}")
    private String versionTitle;
    @Value("${language.api.tip}")
    private String apiTip;
    @Value("${language.engine.type.title}")
    private String engineTypeTitle;
    @Value("${language.group.title}")
    private String groupTitle;
    @Value("${language.group.file.title}")
    private String groupFileTitle;
    @Value("${language.driver.name.title}")
    private String driverNameTitle;
    @Value("${language.clazz.title}")
    private String clazzTitle;
    @Value("${language.driver.paths.tip}")
    private String driverPathsTip;

    @Value("${language.info}")
    private String info;
    @Value("${language.warn}")
    private String warn;
    @Value("${language.error}")
    private String error;
    @Value("${language.settings}")
    private String settings;
    @Value("${language.template}")
    private String template;
    @Value("${language.addDriver}")
    private String addDriver;
    @Value("${language.selectPackage}")
    private String selectPackage;
    @Value("${language.clean}")
    private String clean;
    @Value("${language.databaseConnect}")
    private String databaseConnect;
    @Value("${language.edit}")
    private String edit;
    @Value("${language.copy}")
    private String copy;
    @Value("${language.del}")
    private String del;
    @Value("${language.add}")
    private String add;
    @Value("${language.global}")
    private String global;
    @Value("${language.reset}")
    private String reset;
    @Value("${language.preview}")
    private String preview;
    @Value("${language.defaultCopySuffix}")
    private String defaultCopySuffix;
    @Value("${language.defaultGroupFile}")
    private String defaultGroupFile;
    @Value("${language.addSource}")
    private String addSource;
    @Value("${language.excludeGlobal}")
    private String excludeGlobal;
    @Value("${language.customPreview}")
    private String customPreview;
    @Value("${language.export}")
    private String export;
    @Value("${language.generator}")
    private String generator;
    @Value("${language.remove}")
    private String remove;
    @Value("${language.copyGroupConfirm}")
    private String copyGroupConfirm;
    @Value("${language.copyTemplateConfirm}")
    private String copyTemplateConfirm;
    @Value("${language.delGroupConfirm}")
    private String delGroupConfirm;
    @Value("${language.delTemplateConfirm}")
    private String delTemplateConfirm;
    @Value("${language.delDefaultGroupForbid}")
    private String delDefaultGroupForbid;
    @Value("${language.parseFail}")
    private String parseFail;
    @Value("${language.success}")
    private String success;
    @Value("${language.fail}")
    private String fail;
    @Value("${language.restart}")
    private String restart;
    @Value("${language.driverMisMatch}")
    private String driverMisMatch;
    @Value("${language.inputGroupName}")
    private String inputGroupName;
    @Value("${language.inputTemplateName}")
    private String inputTemplateName;
    @Value("${language.selectTable}")
    private String selectTable;
    @Value("${language.convertTemplateFail}")
    private String convertTemplateFail;
    @Value("${language.previewFail}")
    private String previewFail;
    @Value("${language.cleanFail}")
    private String cleanFail;
    @Value("${language.cleanSuccess}")
    private String cleanSuccess;
    @Value("${language.selectTemplate}")
    private String selectTemplate;
    @Value("${language.databaseDisconnected}")
    private String databaseDisconnected;
    @Value("${language.editDefaultGroupNameForbid}")
    private String editDefaultGroupNameForbid;
    @Value("${language.typeMapper}")
    private String typeMapper;
    @Value("${language.typeMapper.java}")
    private String typeMapperJava;
    @Value("${language.typeMapper.jdbc}")
    private String typeMapperJdbc;
    @Value("${language.existGroup}")
    private String existGroup;
    @Value("${language.existTemplate}")
    private String existTemplate;

    @Value("${language.viewData}")
    private String viewData;
    @Value("${language.view}")
    private String view;
    @Value("${language.help}")
    private String help;

    public JSONObject toJson() {
        String json = JSON.toJSONString(this, SerializerFeature.WriteNullStringAsEmpty);
        return JSONObject.parseObject(json);
    }
}
