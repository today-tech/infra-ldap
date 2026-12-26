'use strict'

// 本地构建可以使用上游或个人分支作为 origin，文档始终链接到项目仓库。
module.exports.register = function () {
  this.on('contentAggregated', ({ contentAggregate }) => {
    for (const component of contentAggregate) {
      for (const origin of component.origins) {
        origin.webUrl = 'https://github.com/today-tech/infra-ldap'
      }
      // 发行包里的“编辑此页”也应使用仓库链接，避免写入构建机的本地路径。
      for (const file of component.files) {
        if (file.src.editUrl) delete file.src.fileUri
      }
    }
  })
}
