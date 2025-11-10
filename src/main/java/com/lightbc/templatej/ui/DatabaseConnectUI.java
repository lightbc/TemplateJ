package com.lightbc.templatej.ui;

import com.intellij.ui.JBColor;
import com.lightbc.templatej.annotation.Text;
import com.lightbc.templatej.entity.*;
import com.lightbc.templatej.reflection.Info;
import com.lightbc.templatej.reflection.LoadLanguage;
import com.lightbc.templatej.util.*;
import lombok.Data;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Objects;


/**
 * 数据库连接面板
 */
@Data
public class DatabaseConnectUI {
    private JPanel mainPanel;
    // 连接名称
    private JTextField name;
    private JTabbedPane generalTip;
    // 驱动列表
    private JComboBox driverName;
    // 主机
    private JTextField host;
    // 端口
    private JTextField port;
    // 用户名
    private JTextField user;
    // 密码
    private JPasswordField password;
    // 数据库
    private JTextField dbName;
    // 数据库连接URL
    private JTextField url;
    // 连接测试
    @Text(alias = "connectTestTip")
    private JButton test;
    // 测试结果反馈
    private JTextArea testResult;
    // 数据库类型列表
    private JComboBox dbType;
    // 添加外部驱动
    private JLabel addDriver;
    @Text
    private JLabel connectNameTitle;
    @Text
    private JLabel dbTypeTitle;
    @Text
    private JLabel driverTitle;
    @Text
    private JLabel hostTitle;
    @Text
    private JLabel userTitle;
    @Text
    private JLabel passwordTitle;
    @Text
    private JLabel dbNameTitle;
    @Text
    private JLabel urlTitle;
    @Text
    private JLabel portTitle;
    // 驱动URL前缀
    private String driverPrefix;
    // 数据库信息处理工具类
    private DatabaseUtil databaseUtil;
    // 驱动信息处理工具类
    private DriverUtil driverUtil;
    // 连接信息对象
    private DatabaseConnect dc;

    public DatabaseConnectUI(DatabaseUtil databaseUtil) {
        this.databaseUtil = databaseUtil;
        this.driverUtil = DriverUtil.getInstance().loadConfig();
        init();
    }

    private void init() {
        LoadLanguage.getInstance().load(this);
        loadDefault();
        addListener();
    }

    private void loadDefault() {
        loadDbType();
        loadDriver();
        loadDefaultPort();

        this.host.setText("localhost");
        this.url.setText(getUrl());
        this.name.setText(this.host.getText());
    }

    private void addListener() {
        addDriverListener();
        addTextFieldListener(this.host, this.port, this.dbName);

        // 连接测试
        this.test.addActionListener(e -> testConnect());
        // 数据库类型选择列表监听
        this.dbType.addItemListener(e -> {
            loadDriver();
            loadDefaultPort();
            completionUrl();
        });
    }

    /**
     * 获取完整数据库连接URL
     */
    private void completionUrl() {
        this.url.setText(getUrl());
    }

    /**
     * 获取数据库连接URL
     *
     * @return url
     */
    private String getUrl() {
        // SQL server连接URL
        String pt = this.port.getText();
        String dName = this.dbName.getText();
        String dn = "sql server".equals(getSelectDbType().toLowerCase()) && StringUtil.isNotEmpty(dName) ? ";database=" + dName : "/" + dName;
        return getDriverPrefix() + this.host.getText() + (StringUtil.isNotEmpty(pt) ? ":" + pt : "") + dn;
    }

    /**
     * 获取连接数据库URL前缀
     *
     * @return URL前缀
     */
    private String getDriverPrefix() {
        return this.driverUtil.getPrefix(getSelectDbType(), getSelectDriverName());
    }

    /**
     * 获取驱动类
     *
     * @return 驱动类
     */
    private String getDriverPackage() {
        String dt = (String) this.driverName.getSelectedItem();
        return this.driverUtil.getDriverPackage(getSelectDbType(), dt);
    }

    /**
     * 测试连接
     */
    public void testConnect() {
        String msg = doConnect().getMsg();
        this.testResult.setText(msg);
    }

    /**
     * 连接
     */
    public void connect() {
        boolean bool = doConnect().isBool();
        // 连接是否存在，不存在更新连接列表
        boolean exist = this.databaseUtil.existDatabaseConnect(this.name.getText());
        if (bool && !exist) {
            this.dc = getConnectInfo(getJdbc());
        }
    }

    /**
     * 执行数据库连接
     *
     * @return 数据库连接结果
     */
    private Result doConnect() {
        // 加载外部驱动
        this.driverUtil.loadExternalDriver(getSelectDbType(), getSelectDriverName());
        JdbcUtil jdbcUtil = JdbcUtil.getInstance();
        return jdbcUtil.getConnection(getJdbc());
    }

    /**
     * 获取连接查询信息
     *
     * @param jdbc 连接信息对象
     * @return 数据库连接信息对象
     */
    private DatabaseConnect getConnectInfo(Jdbc jdbc) {
        // 将面板信息绑定实体类
        Info<DatabaseConnectUI> ir = new Info<>(this);
        EntityUtil<DatabaseConnect> eu = new EntityUtil<>(ir.getInfo(), DatabaseConnect.class);
        DatabaseConnect connect = eu.getObj();
        // 设置驱动类
        connect.setDriverPackage(getDriverPackage());
        return this.databaseUtil.reloadConnection(connect, jdbc);
    }

    /**
     * 获取创建连接对象
     *
     * @return 连接信息对象
     */
    private Jdbc getJdbc() {
        return new Jdbc(this.user.getText(), new String(this.password.getPassword()), this.url.getText(), getDriverPackage(), getSelectDbType());
    }

    /**
     * 加载数据类型列表
     */
    private void loadDbType() {
        ComponentUtil.addComboBoxItems(this.dbType, this.driverUtil.getDbTypeList());
    }

    /**
     * 加载驱动类型列表
     */
    private void loadDriver() {
        ComponentUtil.addComboBoxItems(this.driverName, this.driverUtil.getDriverNameList(getSelectDbType()));
    }

    /**
     * 默认端口类型转换
     */
    private void loadDefaultPort() {
        this.port.setText(String.valueOf(getDefaultPort()));
    }

    /**
     * 加载默认端口
     *
     * @return 默认端口
     */
    private int getDefaultPort() {
        DriverType type = this.driverUtil.getDriverType(getSelectDbType(), getSelectDriverName());
        return Objects.nonNull(type) ? type.getPort() : 0;
    }

    /**
     * 获取选择的数据库类型
     *
     * @return 选择的数据库类型
     */
    private String getSelectDbType() {
        return (String) this.dbType.getSelectedItem();
    }

    /**
     * 获取选择的驱动类型
     *
     * @return 选择的驱动类型
     */
    private String getSelectDriverName() {
        return (String) this.driverName.getSelectedItem();
    }

    /**
     * 监听文本输入框输入
     *
     * @param fields 输入框列表
     */
    private void addTextFieldListener(JTextField... fields) {
        for (JTextField field : fields) {
            field.addKeyListener(new KeyAdapter() {
                @Override
                public void keyReleased(KeyEvent e) {
                    completionUrl();
                }
            });
        }
    }

    /**
     * 添加驱动事件监听
     */
    private void addDriverListener() {
        this.addDriver.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // 添加驱动面板
                AddDriverUI ui = new AddDriverUI(getSelectDbType(), getDriverPrefix(), getDefaultPort());
                DialogUtil dialog = new DialogUtil();
                int re = dialog.showFixedDialog(Language.getInstance().getAddDriver(), ui.getMainPanel());
                // 更新添加外部驱动配置信息，重新加载驱动列表
                if (re == 0) {
                    ui.refreshExternalDriverConfig();
                    loadDriver();
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                // 鼠标移入监听
                addDriver.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                Border bottom = BorderFactory.createMatteBorder(0, 0, 1, 0, JBColor.CYAN);
                addDriver.setBorder(bottom);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                // 鼠标移出监听
                addDriver.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
                Border bottom = BorderFactory.createEmptyBorder();
                addDriver.setBorder(bottom);
            }
        });
    }

}
