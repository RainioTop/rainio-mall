package top.rainio.common.utils;

import com.xxl.tool.core.StringTool;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.Callable;
import java.util.function.Supplier;

/**
 * 企业级Redis分布式锁工具类（集成Redisson WatchDog）
 * 核心：封装锁的获取、释放、续期逻辑，支持WatchDog自动续期
 * 特点：线程安全、自动释放、异常处理完善
 */
@Slf4j
@Component
@ConditionalOnClass(RedissonClient.class)
@ConditionalOnProperty(prefix = "redisson", name = {"mode"})
public class DistributedLockUtils {

    // 注入RedissonClient单例
    @Resource
    private RedissonClient redissonClient;

    /**
     * 校验锁Key的合法性
     *
     * @param lockKey 锁Key
     * @return true=不合法，false=合法
     */
    private boolean validateLockKey(String lockKey) {
        if (StringTool.isEmpty(lockKey)) {
            log.error("分布式锁key不能为空");
            return true;
        }
        return false;
    }

    /**
     * 模式1：获取锁（启用WatchDog自动续期）
     * 特点：不指定锁过期时间，Redisson自动启用WatchDog，默认30秒过期，每10秒续期一次
     *
     * @param lockKey 锁的唯一标识（建议格式：业务名:资源ID，如order:1001）
     * @return 成功返回RLock实例，失败返回null
     */
    public RLock lock(String lockKey) {
        if (validateLockKey(lockKey)) {
            return null;
        }

        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 无参lock()：启用WatchDog，锁不会自动过期，直到调用unlock()
            lock.lock();
            if (log.isDebugEnabled()) {
                log.debug("成功获取分布式锁（WatchDog自动续期），lockKey={}，线程ID={}",
                        lockKey, Thread.currentThread().getId());
            }
            return lock;
        } catch (Exception e) {
            log.error("获取分布式锁失败，lockKey={}", lockKey, e);
            // 释放可能获取到的锁，避免死锁
            safeUnlock(lock);
            return null;
        }
    }

    /**
     * 模式2：获取锁（禁用WatchDog，手动指定过期时间）
     * 特点：指定锁过期时间，WatchDog不生效，锁到时间自动释放（避免死锁）
     *
     * @param lockKey   锁的唯一标识
     * @param leaseTime 锁过期时间（单位：秒）
     * @return 成功返回RLock实例，失败返回null
     */
    public RLock lock(String lockKey, long leaseTime) {
        return lock(lockKey, leaseTime, TimeUnit.SECONDS);
    }

    /**
     * 模式2重载：自定义时间单位
     */
    public RLock lock(String lockKey, long leaseTime, TimeUnit unit) {
        if (validateLockKey(lockKey)) {
            return null;
        }

        if (leaseTime <= 0) {
            log.error("锁过期时间必须大于0，lockKey={}", lockKey);
            return null;
        }

        RLock lock = redissonClient.getLock(lockKey);
        try {
            // 指定过期时间：禁用WatchDog，锁到期自动释放
            lock.lock(leaseTime, unit);
            if (log.isDebugEnabled()) {
                log.debug("成功获取分布式锁（指定过期时间），lockKey={}，leaseTime={}{}，线程ID={}",
                        lockKey, leaseTime, unit, Thread.currentThread().getId());
            }
            return lock;
        } catch (Exception e) {
            log.error("获取分布式锁（指定过期时间）失败，lockKey={}", lockKey, e);
            safeUnlock(lock);
            return null;
        }
    }

    /**
     * 模式3：尝试获取锁（带等待时间，支持超时放弃）
     * 注意：调用者必须保存返回的RLock实例用于后续释放
     *
     * @param lockKey   锁的唯一标识
     * @param waitTime  最大等待时间（超时放弃获取锁）
     * @param leaseTime 锁过期时间（0表示启用WatchDog）
     * @param unit      时间单位
     * @return 成功返回RLock实例，失败返回null
     */
    public RLock tryLock(String lockKey, long waitTime, long leaseTime, TimeUnit unit) {
        if (validateLockKey(lockKey)) {
            return null;
        }

        RLock lock = redissonClient.getLock(lockKey);
        try {
            boolean success = lock.tryLock(waitTime, leaseTime, unit);
            if (success) {
                if (log.isDebugEnabled()) {
                    log.debug("尝试获取分布式锁成功，lockKey={}，waitTime={}，leaseTime={}，线程ID={}",
                            lockKey, waitTime, leaseTime, Thread.currentThread().getId());
                }
                return lock;
            } else {
                if (log.isDebugEnabled()) {
                    log.debug("尝试获取分布式锁超时，lockKey={}，等待时间={}{}",
                            lockKey, waitTime, unit);
                }
                return null;
            }
        } catch (InterruptedException e) {
            log.warn("尝试获取分布式锁被中断，lockKey={}", lockKey, e);
            Thread.currentThread().interrupt(); // 恢复中断状态
            return null;
        } catch (Exception e) {
            log.error("尝试获取分布式锁异常，lockKey={}", lockKey, e);
            return null;
        }
    }

    /**
     * 便捷方法：尝试获取锁（带等待时间，使用WatchDog自动续期）
     */
    public RLock tryLockWithWatchDog(String lockKey, long waitTime, TimeUnit unit) {
        return tryLock(lockKey, waitTime, 0, unit);
    }

    /**
     * 便捷方法：尝试获取锁（带等待时间，指定过期时间）
     */
    public RLock tryLock(String lockKey, long waitTime, long leaseTime) {
        return tryLock(lockKey, waitTime, leaseTime, TimeUnit.SECONDS);
    }

    /**
     * 安全释放分布式锁
     * 核心：校验锁持有者，避免误释放其他线程的锁
     *
     * @param lock RLock实例
     */
    public void unlock(RLock lock) {
        if (lock == null) {
            log.warn("释放分布式锁失败：锁实例为null");
            return;
        }

        try {
            // 关键校验：只有当前线程持有该锁，才允许释放
            if (lock.isHeldByCurrentThread()) {
                if (lock.isLocked()) {
                    lock.unlock();
                    if (log.isDebugEnabled()) {
                        log.debug("成功释放分布式锁，lockKey={}，线程ID={}",
                                lock.getName(), Thread.currentThread().getId());
                    }
                } else {
                    log.warn("锁已自动释放或已过期，lockKey={}", lock.getName());
                }
            } else {
                log.warn("释放分布式锁失败：当前线程不是锁持有者，lockKey={}，当前线程ID={}",
                        lock.getName(), Thread.currentThread().getId());
            }
        } catch (IllegalMonitorStateException e) {
            log.warn("释放分布式锁失败：锁状态异常（可能已自动释放），lockKey={}", lock.getName());
        } catch (Exception e) {
            log.error("释放分布式锁异常，lockKey={}", lock.getName(), e);
        }
    }

    /**
     * ========================= 模板方法（推荐使用） =========================
     * 自动管理锁的获取和释放，避免忘记释放锁
     */

    /**
     * 模板方法1：执行无返回值的任务（使用WatchDog自动续期）
     *
     * @param lockKey  锁的唯一标识
     * @param waitTime 等待锁的最大时间
     * @param unit     时间单位
     * @param task     要执行的任务
     * @throws LockAcquireException 获取锁失败时抛出
     * @throws RuntimeException     任务执行异常时抛出
     */
    public void executeWithLock(String lockKey, long waitTime, TimeUnit unit, Runnable task) {
        RLock lock = null;
        try {
            lock = tryLockWithWatchDog(lockKey, waitTime, unit);
            if (lock == null) {
                throw new LockAcquireException("获取分布式锁失败，lockKey=" + lockKey);
            }
            task.run();
        } finally {
            if (lock != null) {
                unlock(lock);
            }
        }
    }

    /**
     * 模板方法2：执行有返回值的任务（使用WatchDog自动续期）
     *
     * @param lockKey  锁的唯一标识
     * @param waitTime 等待锁的最大时间
     * @param unit     时间单位
     * @param task     要执行的任务
     * @param <T>      返回值类型
     * @return 任务执行结果
     * @throws LockAcquireException 获取锁失败时抛出
     * @throws RuntimeException     任务执行异常时抛出
     */
    public <T> T executeWithLock(String lockKey, long waitTime, TimeUnit unit, Supplier<T> task) {
        RLock lock = null;
        try {
            lock = tryLockWithWatchDog(lockKey, waitTime, unit);
            if (lock == null) {
                throw new LockAcquireException("获取分布式锁失败，lockKey=" + lockKey);
            }
            return task.get();
        } finally {
            if (lock != null) {
                unlock(lock);
            }
        }
    }

    /**
     * 模板方法3：执行有返回值的任务（指定锁过期时间）
     *
     * @param lockKey   锁的唯一标识
     * @param waitTime  等待锁的最大时间
     * @param leaseTime 锁的过期时间
     * @param unit      时间单位
     * @param task      要执行的任务
     * @param <T>       返回值类型
     * @return 任务执行结果
     * @throws LockAcquireException 获取锁失败时抛出
     * @throws RuntimeException     任务执行异常时抛出
     */
    public <T> T executeWithLock(String lockKey, long waitTime, long leaseTime,
                                 TimeUnit unit, Supplier<T> task) {
        RLock lock = null;
        try {
            lock = tryLock(lockKey, waitTime, leaseTime, unit);
            if (lock == null) {
                throw new LockAcquireException("获取分布式锁失败，lockKey=" + lockKey);
            }
            return task.get();
        } finally {
            if (lock != null) {
                unlock(lock);
            }
        }
    }

    /**
     * 模板方法4：执行有返回值的任务（带异常处理）
     *
     * @param lockKey  锁的唯一标识
     * @param waitTime 等待锁的最大时间
     * @param unit     时间单位
     * @param task     要执行的任务（可抛出异常）
     * @param <T>      返回值类型
     * @return 任务执行结果
     * @throws LockAcquireException 获取锁失败时抛出
     * @throws Exception            任务执行异常时抛出
     */
    public <T> T executeWithLockThrowing(String lockKey, long waitTime, TimeUnit unit,
                                         Callable<T> task) throws Exception {
        RLock lock = null;
        try {
            lock = tryLockWithWatchDog(lockKey, waitTime, unit);
            if (lock == null) {
                throw new LockAcquireException("获取分布式锁失败，lockKey=" + lockKey);
            }
            return task.call();
        } finally {
            if (lock != null) {
                unlock(lock);
            }
        }
    }

    /**
     * 模板方法5：执行任务（自定义获取锁失败处理）
     *
     * @param lockKey      锁的唯一标识
     * @param waitTime     等待锁的最大时间
     * @param unit         时间单位
     * @param task         要执行的任务
     * @param onLockFailed 获取锁失败时的回调
     * @param <T>          返回值类型
     * @return 任务执行结果或回调结果
     */
    public <T> T executeWithLock(String lockKey, long waitTime, TimeUnit unit,
                                 Supplier<T> task, Supplier<T> onLockFailed) {
        RLock lock = null;
        try {
            lock = tryLockWithWatchDog(lockKey, waitTime, unit);
            if (lock == null) {
                log.warn("获取分布式锁失败，执行降级逻辑，lockKey={}", lockKey);
                return onLockFailed.get();
            }
            return task.get();
        } finally {
            if (lock != null) {
                unlock(lock);
            }
        }
    }

    /**
     * 便捷方法：默认等待3秒
     */
    public void executeWithLock(String lockKey, Runnable task) {
        executeWithLock(lockKey, 3, TimeUnit.SECONDS, task);
    }

    /**
     * 便捷方法：默认等待3秒，有返回值
     */
    public <T> T executeWithLock(String lockKey, Supplier<T> task) {
        return executeWithLock(lockKey, 3, TimeUnit.SECONDS, task);
    }

    /**
     * 安全解锁方法（内部使用）
     */
    private void safeUnlock(RLock lock) {
        if (lock == null) {
            return;
        }
        try {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        } catch (Exception e) {
            // 忽略解锁异常
            log.debug("安全解锁时发生异常（忽略）", e);
        }
    }

    /**
     * 获取锁失败异常（自定义异常）
     */
    public static class LockAcquireException extends RuntimeException {
        public LockAcquireException(String message) {
            super(message);
        }
    }

    /**
     * ========================= 其他工具方法 =========================
     */

    /**
     * 检查当前线程是否持有指定锁
     */
    public boolean isHeldByCurrentThread(String lockKey) {
        if (validateLockKey(lockKey)) {
            return false;
        }
        RLock lock = redissonClient.getLock(lockKey);
        return lock.isHeldByCurrentThread();
    }

    /**
     * 获取锁的剩余过期时间（毫秒）
     * 返回-1表示锁不存在，返回-2表示锁存在但没有设置过期时间（WatchDog模式）
     */
    public long getRemainingTime(String lockKey) {
        if (validateLockKey(lockKey)) {
            return -1;
        }
        RLock lock = redissonClient.getLock(lockKey);
        return lock.remainTimeToLive();
    }

    /**
     * 强制释放锁（不检查持有者）
     * 警告：慎用！仅用于异常情况下的锁清理
     */
    public void forceUnlock(String lockKey) {
        if (validateLockKey(lockKey)) {
            return;
        }
        RLock lock = redissonClient.getLock(lockKey);
        try {
            lock.forceUnlock();
            log.warn("强制释放分布式锁，lockKey={}", lockKey);
        } catch (Exception e) {
            log.error("强制释放分布式锁异常，lockKey={}", lockKey, e);
        }
    }
}