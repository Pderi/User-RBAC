import { ref, onUnmounted } from 'vue'

/**
 * 创建组件卸载状态管理
 * 用于防止组件卸载后继续执行异步操作
 */
export function useComponentUnmounted() {
  const isUnmounted = ref(false)

  onUnmounted(() => {
    isUnmounted.value = true
  })

  return isUnmounted
}

/**
 * 安全执行异步操作
 * 在组件卸载后不会执行回调
 */
export function safeAsync<T>(
  isUnmounted: { value: boolean },
  asyncFn: () => Promise<T>,
  onSuccess?: (result: T) => void,
  onError?: (error: any) => void,
  onFinally?: () => void
) {
  return asyncFn()
    .then(result => {
      if (!isUnmounted.value && onSuccess) {
        onSuccess(result)
      }
      return result
    })
    .catch(error => {
      if (!isUnmounted.value && onError) {
        onError(error)
      }
      throw error
    })
    .finally(() => {
      if (!isUnmounted.value && onFinally) {
        onFinally()
      }
    })
}
