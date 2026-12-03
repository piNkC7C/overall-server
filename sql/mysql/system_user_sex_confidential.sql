-- 用户性别字典补 0=Confidential（保密），对齐 SexEnum.UNKNOWN；幂等
SET NAMES utf8mb4;

INSERT INTO `system_dict_data` (
  `id`, `sort`, `label`, `value`, `dict_type`, `status`, `color_type`, `css_class`,
  `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`
)
SELECT
  t.next_id, 0, 'Confidential', '0', 'system_user_sex', 0, 'info', '',
  'Confidential', '1', NOW(), '1', NOW(), b'0'
FROM (SELECT IFNULL(MAX(`id`), 0) + 1 AS next_id FROM `system_dict_data`) t
WHERE NOT EXISTS (
  SELECT 1
  FROM `system_dict_data`
  WHERE `dict_type` = 'system_user_sex'
    AND `value` = '0'
    AND `deleted` = b'0'
);

-- 男 / 女排序保持 1、2
UPDATE `system_dict_data`
SET `sort` = 1, `updater` = '1', `update_time` = NOW()
WHERE `dict_type` = 'system_user_sex' AND `value` = '1' AND `deleted` = b'0';

UPDATE `system_dict_data`
SET `sort` = 2, `updater` = '1', `update_time` = NOW()
WHERE `dict_type` = 'system_user_sex' AND `value` = '2' AND `deleted` = b'0';
