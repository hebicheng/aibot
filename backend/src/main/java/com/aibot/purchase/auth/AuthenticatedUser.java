package com.aibot.purchase.auth;

/**
 * 当前请求的生效身份。
 *
 * <p>普通用户：id 就是本人，realUserId 为 null，superAdmin 为 false。
 *
 * <p>超级用户切换身份（X-Act-As）：id 是被查看的用户，realUserId / realNickname 是超管本人，
 * 这样所有既有业务代码仍然只用 {@code id} 做数据隔离，无需任何改动。
 */
public record AuthenticatedUser(
    String id,
    String openId,
    String nickname,
    String companyName,
    String roleName,
    String realUserId,
    String realNickname,
    boolean superAdmin
) {
  /** 超级用户的角色名（users.role_name）。 */
  public static final String SUPER_ADMIN_ROLE = "超管";

  /** 是否正在以他人身份浏览。 */
  public boolean actingAs() {
    return realUserId != null && !realUserId.equals(id);
  }

  /**
   * 积分计费主体：切换身份时由真实登录的超级用户承担 AI 消耗，否则就是本人。
   *
   * <p>与 {@link #id()} 刻意分开：业务数据仍归被切换用户，只有积分账户/消费流水记在超管名下。
   */
  public String billingUserId() {
    return actingAs() ? realUserId : id;
  }

  public static boolean isSuperAdminRole(String roleName) {
    return roleName != null && SUPER_ADMIN_ROLE.equals(roleName.trim());
  }

  /** 切换为目标用户后的身份，保留超管本人信息。 */
  public AuthenticatedUser actAs(AuthenticatedUser target) {
    return new AuthenticatedUser(
        target.id(),
        target.openId(),
        target.nickname(),
        target.companyName(),
        target.roleName(),
        id,
        nickname,
        true
    );
  }
}
