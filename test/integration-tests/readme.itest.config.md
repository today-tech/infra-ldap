## INFRA LDAP 集成测试配置

默认情况下，INFRA LDAP 集成测试使用进程内的 ApacheDS 实例。
如需连接外部 LDAP 服务器，请设置以下 JVM 系统属性：

* `-Dinfra.profiles.active=no-apacheds`：使用外部 LDAP 服务器时必填。
* `-Durl=<LDAP 服务器地址>`：默认 `ldap://127.0.0.1:389`。
* `-DuserDn=<LDAP 用户 DN>`
* `-Dpassword=<LDAP 密码>`
* `-Dbase=<LDAP 基础 DN>`：基础节点必须存在，测试会清空该节点下的数据。
* `-Dadtest`：跳过依赖 Active Directory 不支持或难以配置的 LDAP 功能的测试。
