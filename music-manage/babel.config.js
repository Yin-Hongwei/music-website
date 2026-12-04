module.exports = {
  presets: [
    '@vue/cli-plugin-babel/preset'
  ],
  // naive-ui >= 2.45 的 qrcodegen.mjs 使用 static class blocks，
  // Vue CLI 5 的默认 Babel preset 不转译该语法，需显式加上插件。
  plugins: ['@babel/plugin-transform-class-static-block']
}
