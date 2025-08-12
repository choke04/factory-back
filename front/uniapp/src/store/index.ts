import { Store, createStore } from 'vuex';

// 导入各个模块
import user from './modules/user';

// 导入 getters
import getters from './getters';

// 定义根状态接口（如果需要更详细的类型定义，可以扩展这个接口）
interface RootState {
  user: any; // 替换为具体的 user 模块状态类型
  home: any; // 替换为具体的 home 模块状态类型
}

// 创建 Vuex Store
const store: Store<RootState> = createStore({
  modules: {
    user,
  },
  getters
});

export default store;
