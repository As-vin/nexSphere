import { ref } from 'vue'

export type FunctionType =
  // 数据查询 - 会员
  | 'QUERY_TODAY_MEMBER'
  | 'QUERY_MEMBER_COUNT'
  | 'QUERY_MEMBER_LIST'
  | 'QUERY_TOP_MEMBER'
  | 'QUERY_MEMBER_BY_KEYWORD'
  // 数据查询 - 营收
  | 'QUERY_TODAY_REVENUE'
  | 'QUERY_MONTH_REVENUE'
  // 页面导航
  | 'NAVIGATE_MEMBER'
  | 'NAVIGATE_STRATEGY'
  | 'NAVIGATE_DASHBOARD'
  | 'NAVIGATE_PROFILE'
  | 'NAVIGATE_WORKBENCH'
  | 'NAVIGATE_SETTINGS'
  // 系统操作
  | 'CHANGE_THEME'
  // 系统信息
  | 'QUERY_TIME'
  | 'QUERY_DATE'
  | 'QUERY_USER_INFO'
  | 'QUERY_WEEKDAY'
  // 工具
  | 'CALCULATE'
  // 社交/闲聊
  | 'GREETING'
  | 'HELP'
  | 'THANKS'
  | 'GOODBYE'
  | 'PRAISE'
  | 'COMPLAINT'
  | 'JOKE'
  | 'MOOD'
  // 会员操作
  | 'MEMBER_CREATE'
  | 'MEMBER_UPDATE'
  | 'MEMBER_DELETE'
  | 'MEMBER_RECHARGE'
  | 'MEMBER_CONSUME'
  // 会员查询
  | 'QUERY_MEMBER_BALANCE'
  | 'QUERY_MEMBER_DETAIL'
  // 上下文响应
  | 'CONTEXT_SELECT'
  | 'CONTEXT_CONFIRM'
  | 'CONTEXT_CANCEL'
  // 未知
  | 'UNKNOWN'

export interface AssistantReply {
  content: string
  functionType: FunctionType
  suggestions?: string[]
  extraData?: Record<string, any>
}

/**
 * 对话上下文（用于多轮交互）
 */
interface ChatContext {
  lastIntent: FunctionType | null
  lastOptions: string[] | null
  lastOptionValues: string[] | null
  lastData: any | null
  awaitingConfirm: boolean
  confirmAction: FunctionType | null
}

const context = ref<ChatContext>({
  lastIntent: null,
  lastOptions: null,
  lastOptionValues: null,
  lastData: null,
  awaitingConfirm: false,
  confirmAction: null
})

/* ===================== 主题配置 ===================== */

const themeList = [
  { key: 'nordic', name: '北欧冰川', desc: '清新冷静的北欧风格' },
  { key: 'galaxy', name: '星河紫境', desc: '深邃梦幻的紫色星空' },
  { key: 'sakura', name: '樱花幻境', desc: '温柔浪漫的粉色系' },
  { key: 'aurora', name: '极光森林', desc: '生机勃勃的自然绿' },
  { key: 'champagne', name: '香槟金曜', desc: '优雅奢华的金色调' },
  { key: 'macaron', name: '画境流年', desc: '温暖相册的胶片记忆色系' },
  { key: 'cyber', name: '赛博霓虹', desc: '未来科技的霓虹风格' },
  { key: 'abyss', name: '深海潜航', desc: '神秘深邃的海洋蓝' }
]

const themeKeywordMap: Record<string, string> = {}
themeList.forEach(t => {
  themeKeywordMap[t.name] = t.key
  themeKeywordMap[t.key] = t.key
})
// 单字/简写映射
themeList.forEach(t => {
  if (t.name.includes('北欧')) { themeKeywordMap['北欧'] = t.key; themeKeywordMap['冰川'] = t.key }
  if (t.name.includes('星河')) { themeKeywordMap['星河'] = t.key; themeKeywordMap['紫境'] = t.key }
  if (t.name.includes('樱花')) { themeKeywordMap['樱花'] = t.key; themeKeywordMap['幻境'] = t.key }
  if (t.name.includes('极光')) { themeKeywordMap['极光'] = t.key; themeKeywordMap['森林'] = t.key }
  if (t.name.includes('香槟')) { themeKeywordMap['香槟'] = t.key; themeKeywordMap['金曜'] = t.key }
  if (t.name.includes('画境')) { themeKeywordMap['画境'] = t.key; themeKeywordMap['流年'] = t.key }
  if (t.name.includes('赛博')) { themeKeywordMap['赛博'] = t.key; themeKeywordMap['霓虹'] = t.key }
  if (t.name.includes('深海')) { themeKeywordMap['深海'] = t.key; themeKeywordMap['潜航'] = t.key }
})

function detectTheme(text: string): string | null {
  for (const [key, value] of Object.entries(themeKeywordMap)) {
    if (text.includes(key)) return value
  }
  return null
}

/* ===================== 意图定义 ===================== */

interface IntentDef {
  type: FunctionType
  patterns: RegExp[]
  response: string | ((match: RegExpMatchArray | null, input: string) => string)
  priority?: number
}

function buildIntents(): IntentDef[] {
  return [
    /* ---------- 1. 问候/寒暄 ---------- */
    {
      type: 'GREETING',
      patterns: [
        /^(你好|您好|嗨|嘿|哈喽|hello|hi|hey|在吗|在不在|在么|在嘛|早上好|中午好|下午好|晚上好)/i,
        /^(打招呼|问候)/
      ],
      response: () => getGreeting(),
      priority: 10
    },

    /* ---------- 2. 会员数据查询 ---------- */
    {
      type: 'QUERY_TODAY_MEMBER',
      patterns: [
        /(今天|今日|本日|这天|当天).*?(新增|新|增加|注册|来了|加入|办理).*?会员/,
        /会员.*?(今天|今日|本日).*?(新增|新|增加|注册)/,
        /今天.*?(来了|新增|注册|加入|办理).*?(多少|几个|几位|几个).*?会员/,
        /今日新增会员/,
        /今天办理会员/,
        /新会员.*?(多少|几个|数量)/
      ],
      response: '正在为您查询今日新增会员数据，请稍候...'
    },
    {
      type: 'QUERY_MEMBER_COUNT',
      patterns: [
        /(总共|一共|合计|全部|目前|当前|现在|系统).*?(多少|几个|几位|多少位|数量).*?会员/,
        /会员.*?(总数|总量|人数|数量|规模|概况)/,
        /(查询|查看|统计).*?会员.*?(总数|数量|人数|规模)/,
        /有多少.*?(个|位)?会员/,
        /会员.*?多(少|不多)/
      ],
      response: '正在为您统计会员总数...'
    },
    {
      type: 'QUERY_MEMBER_LIST',
      patterns: [
        /(查看|列出|显示|给我|展示).*?(所有|全部|近期|最近).*?会员/,
        /会员.*?(列表|名单|一览)/,
        /最近.*?(办|开|新增).*?会员/,
        /(看看|瞧瞧).*?会员/,
        /会员.*?(信息|资料|数据)/
      ],
      response: '正在为您获取会员列表，请稍候...'
    },
    {
      type: 'QUERY_TOP_MEMBER',
      patterns: [
        /(余额|钱多|充值最多|消费最多|最活跃|vip|高端).*?会员/,
        /会员.*?(排行|排名|top|前几|最多)/,
        /(谁|哪位).*?(充值|消费|余额).*?最多/,
        /(最|排名).*?(高|多).*?(消费|充值|余额)/
      ],
      response: '正在为您查询会员排行数据...'
    },
    {
      type: 'QUERY_MEMBER_BY_KEYWORD',
      patterns: [
        /(查找|搜索|查询|找|搜).*?会员.*?(名字|姓名|手机|电话|号码|编号|id)/,
        /(名字|姓名|手机|电话)叫?.*?的?会员/,
        /会员.*?(名字|姓名|手机|电话)是/
      ],
      response: '请告诉我您要查找的会员姓名、手机号或编号，我会帮您搜索。'
    },

    /* ---------- 3. 营收数据查询 ---------- */
    {
      type: 'QUERY_TODAY_REVENUE',
      patterns: [
        /(今天|今日|本日|这天|当天).*?(营收|收入|营业额|销售额|金额|流水|业绩)/,
        /(营收|收入|营业额|业绩).*?(多少|查询|查看|统计)/,
        /今日营收/,
        /(查询|查看|统计).*?(营收|收入|营业额|业绩)/,
        /今天.*?(赚|挣|收).*?多少/
      ],
      response: '正在为您查询今日营收数据...'
    },
    {
      type: 'QUERY_MONTH_REVENUE',
      patterns: [
        /(本月|这个月|这月|当月|月).*?(营收|收入|营业额|销售额|金额|流水|业绩)/,
        /(本月|月).*?(营收|收入|营业额|业绩).*?(多少|查询|统计)/,
        /这个月.*?(赚|挣|收).*?多少/
      ],
      response: '正在为您查询本月营收数据...'
    },

    /* ---------- 6. 页面导航 ---------- */
    {
      type: 'NAVIGATE_MEMBER',
      patterns: [
        /(去|打开|进入|跳转|到|前往).*?会员/,
        /会员.*?(页面|模块|管理|列表)/,
        /(打开|进入).*?会员.*?(页面|管理)/,
        /我要看?.*?会员/
      ],
      response: '正在为您跳转到会员管理页面...'
    },
    {
      type: 'NAVIGATE_STRATEGY',
      patterns: [
        /(去|打开|进入|跳转|到|前往).*?(策略|设置|配置|系统设置)/,
        /(策略|设置|配置).*?(页面|模块)/,
        /我要.*?(设置|配置)/
      ],
      response: '正在为您跳转到策略配置页面...'
    },
    {
      type: 'NAVIGATE_DASHBOARD',
      patterns: [
        /(去|打开|进入|跳转|到|前往).*?(看板|大屏|数据|dashboard|统计|报表)/,
        /(数据看板|可视化大屏|统计报表|dashboard)/,
        /我要看?.*?(数据|报表|统计)/
      ],
      response: '正在为您跳转到数据看板页面...'
    },
    {
      type: 'NAVIGATE_PROFILE',
      patterns: [
        /(去|打开|进入|跳转|到|前往).*?(个人中心|我的|个人信息|资料)/,
        /(个人中心|我的页面|个人信息)/,
        /我要.*?(改资料|改信息|看个人信息)/
      ],
      response: '正在为您跳转到个人中心...'
    },
    {
      type: 'NAVIGATE_WORKBENCH',
      patterns: [
        /(去|回|打开|进入|跳转|到|前往).*?(工作台|首页|主页|桌面)/,
        /(工作台|首页|主页)/,
        /我要回?.*?工作台/
      ],
      response: '正在为您跳转到工作台...'
    },
    {
      type: 'NAVIGATE_SETTINGS',
      patterns: [
        /(去|打开|进入|跳转|到|前往).*?(系统设置|设置|偏好|选项)/,
        /(系统设置|设置页面)/,
        /我要.*?(设置|改设置)/
      ],
      response: '正在为您打开系统设置...'
    },

    /* ---------- 7. 系统信息 ---------- */
    {
      type: 'QUERY_TIME',
      patterns: [
        /(现在|当前|目前).*?(几点|时间|时分)/,
        /几点了/,
        /什么.*?(时间|时候)/,
        /(告诉|说).*?(时间|几点)/
      ],
      response: () => {
        const now = new Date()
        return `现在是 ${now.getHours().toString().padStart(2, '0')}:${now.getMinutes().toString().padStart(2, '0')}:${now.getSeconds().toString().padStart(2, '0')}`
      }
    },
    {
      type: 'QUERY_DATE',
      patterns: [
        /(今天|今|当前|目前).*?(日期|几号|年月日)/,
        /今天.*?(几号|什么日子|星期几)/,
        /(告诉|说).*?(日期|几号)/
      ],
      response: () => {
        const now = new Date()
        const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
        return `今天是 ${now.getFullYear()}年${now.getMonth() + 1}月${now.getDate()}日 ${weekdays[now.getDay()]}`
      }
    },
    {
      type: 'QUERY_WEEKDAY',
      patterns: [
        /今天.*?(星期几|周几|礼拜几)/,
        /(星期几|周几|礼拜几)/
      ],
      response: () => {
        const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
        return `今天${weekdays[new Date().getDay()]}。`
      }
    },
    {
      type: 'QUERY_USER_INFO',
      patterns: [
        /(我|当前|登录).*?(是谁|信息|资料|昵称|名字|账号)/,
        /(显示|查看|告诉我).*?(我的|当前).*?(信息|资料|身份)/,
        /(我|当前用户).*?(谁|什么身份)/
      ],
      response: '正在为您查询当前登录信息...'
    },
    {
      type: 'QUERY_SYSTEM_INFO',
      patterns: [
        /(系统|平台).*?(版本|信息|状态|概况)/,
        /这是什么.*?(系统|平台|版本)/,
        /(告诉|介绍).*?NexSphere/
      ],
      response: 'NexSphere 智慧平台 V1.8.0，基于 Spring Boot 3 + Vue 3 构建，支持会员管理、设备中心、策略配置、数据看板等功能。'
    },

    /* ---------- 8. 工具 ---------- */
    {
      type: 'CALCULATE',
      patterns: [
        /^(计算|算一下|帮我算|求).*?([\d\+\-\*\/\(\)\.\s%]+)/,
        /^([\d\+\-\*\/\(\)\.\s%]+).*?(等于|是多少|=?)$/,
        /^(\d+\s*[\+\-\*\/\%]\s*\d+)/
      ],
      response: (_match, input) => {
        try {
          // 提取计算表达式
          const exprMatch = input.match(/([\d\+\-\*\/\(\)\.\s%]+)/)
          if (!exprMatch) return '我没有识别到有效的计算式，请尝试说"计算 100 + 200"'
          const expr = exprMatch[1].replace(/%/g, '/100')
          // eslint-disable-next-line no-new-func
          const result = new Function('return (' + expr + ')')()
          return `计算结果：**${result}**`
        } catch {
          return '计算式有点复杂，我没有算出来，请检查一下表达式是否正确。'
        }
      }
    },

    /* ---------- 9. 社交/闲聊 ---------- */
    {
      type: 'THANKS',
      patterns: [
        /^(谢谢|感谢|多谢|谢了|thx|thanks|thank you|3q)/i,
        /(非常|太|很).*?(感谢|谢谢)/,
        /帮大忙了/,
        /辛苦(了|啦)/
      ],
      response: () => {
        const replies = [
          '不客气，随时为您服务！',
          '能帮上忙就好，有问题随时找我。',
          '很高兴能帮到您，这是应该的。',
          '不用谢，有困难随时找我！'
        ]
        return replies[Math.floor(Math.random() * replies.length)]
      }
    },
    {
      type: 'GOODBYE',
      patterns: [
        /^(再见|拜拜|bye| goodbye|see you|再会|回见|回头见|下次见|我先走了|下线|退出)/i,
        /(明天|下次|晚点).*?(见|聊|说)/
      ],
      response: () => {
        const replies = [
          '再见，祝您工作顺利！',
          '拜拜，有问题随时回来找我。',
          '好的，期待下次为您服务！',
          '再见，注意休息哦。'
        ]
        return replies[Math.floor(Math.random() * replies.length)]
      }
    },
    {
      type: 'PRAISE',
      patterns: [
        /^(真棒|厉害|牛|优秀|完美|不错|很好|太好了|可以啊|强|666|牛啊|赞|好棒)/,
        /(你|助手).*?(真|太|好|很)?(棒|厉害|牛|优秀|聪明|强|智能)/,
        /^(good|great|awesome|nice|perfect|well done|excellent)/i
      ],
      response: () => {
        const replies = [
          '谢谢夸奖，我会继续努力的！',
          '哈哈，被夸得有点不好意思了，为您服务是我的荣幸。',
          '感谢您的认可，我会不断学习变得更聪明！',
          '听到您这么说我很开心，我会继续加油的！'
        ]
        return replies[Math.floor(Math.random() * replies.length)]
      }
    },
    {
      type: 'COMPLAINT',
      patterns: [
        /^(好慢|太慢|卡顿|不好用|垃圾|差劲|失望|笨|傻|蠢|无语)/,
        /(你|助手).*?(太|好)?(慢|笨|傻|蠢|差|烂|没用|没用)/,
        /(回答|回复|结果).*?(不对|错误|有问题|差)/,
        /^(wrong|bad|terrible|stupid|slow)/i
      ],
      response: () => {
        const replies = [
          '抱歉让您不满意了，我会继续努力改进的。',
          '对不起，这次没做好。您可以告诉我具体哪里有问题，我会记下来改进。',
          '非常抱歉，我会把这次的问题反馈给开发团队，争取下次做得更好。',
          '抱歉给您带来了不好的体验，您可以尝试输入"帮助"查看我的全部能力。'
        ]
        return replies[Math.floor(Math.random() * replies.length)]
      }
    },
    {
      type: 'JOKE',
      patterns: [
        /^(讲个笑话|说个笑话|来段笑话|讲个段子|来段段子|逗我笑|搞笑|幽默)/,
        /(讲|说|来).*?(笑话|段子|搞笑的)/
      ],
      response: () => {
        const jokes = [
          '程序员最讨厌的四件事：1. 写注释 2. 写文档 3. 别人不写注释 4. 别人不写文档',
          '为什么程序员总是分不清圣诞节和万圣节？因为 Oct 31 == Dec 25。',
          '一个程序员走进酒吧，举起两根手指说："我要一杯啤酒。"酒保问："为什么举两根手指？"程序员说："这是二进制。"',
          '产品经理："这个功能很简单，就是点一下出个结果。"程序员："那你来？"产品经理："我要是会写代码还要你干嘛？"程序员："那我要是能做产品还要你干嘛？"'
        ]
        return jokes[Math.floor(Math.random() * jokes.length)]
      }
    },
    {
      type: 'MOOD',
      patterns: [
        /^(我好累|我累了|烦|郁闷|不开心|难过|无聊|没劲|压力大|焦虑)/,
        /(心情|状态|情绪).*?(不好|差|糟|低落)/,
        /(今天|最近).*?(不顺|倒霉|糟心)/
      ],
      response: () => {
        const replies = [
          '辛苦了，工作累了就休息一下吧。来杯咖啡提提神？',
          '我理解您的感受，工作压力大的时候可以适当放松。需要我帮您打开数据看板看看今天的业绩有没有让您开心一点？',
          '别灰心，每个困难都是成长的机会。如果需要，我可以帮您处理一些重复性的查询工作，让您轻松一点。'
        ]
        return replies[Math.floor(Math.random() * replies.length)]
      }
    },

    /* ---------- 10. 会员查询补充 ---------- */
    {
      type: 'QUERY_MEMBER_BALANCE',
      patterns: [
        /([^\s充扣消删修查增]{1,6}).*?(?:会员)?.*?(?:余额|还有多少钱|剩多少|剩余多少|账户里)/,
        /(?:查(?:询|一下)?|看).*?(?:会员)?([^\s充扣消删修查增]{1,6}).*?(?:余额|还有多少钱|剩多少)/
      ],
      response: '正在查询会员余额...'
    },
    {
      type: 'QUERY_MEMBER_DETAIL',
      patterns: [
        /(?:查(?:询|一下)?|看|找).*?(?:会员)?([^\s充扣消删修查增]{1,6}).*?(?:详情|信息|资料|情况)/,
        /([^\s充扣消删修查增]{1,6}).*?(?:会员)?.*?(?:详情|信息|资料|情况)/
      ],
      response: '正在查询会员详情...'
    },

    /* ---------- 11. 帮助 ---------- */
    {
      type: 'HELP',
      patterns: [
        /^(帮助|help|能做什么|有什么功能|功能列表|怎么使用|使用说明|怎么用|教教我)/i,
        /(可以|能).*?(做什么|帮我什么|干点什么)/,
        /(不会用|不知道|不清楚).*?(怎么|如何)/,
        /^(指令|命令|功能)/
      ],
      response: getHelpText
    }
  ]
}

const knownIntents = buildIntents()

/* ===================== 回复生成函数 ===================== */

function getGreeting(): string {
  const hour = new Date().getHours()
  let period = '晚上'
  if (hour >= 5 && hour < 11) period = '早上'
  else if (hour >= 11 && hour < 14) period = '中午'
  else if (hour >= 14 && hour < 18) period = '下午'

  const greetings = [
    `${period}好！我是 NexSphere 智能助手。有什么可以帮您的吗？`,
    `${period}好！今天工作辛苦了，需要我帮您查数据还是做点什么？`,
    `${period}好！您可以问我会员、营收等数据，也可以让我帮您切换主题或跳转页面。`
  ]
  return greetings[Math.floor(Math.random() * greetings.length)]
}

function getWelcomeMessage(): string {
  return getGreeting()
}

function getHelpText(): string {
  return `我是 NexSphere 智慧空间平台的智能助手。我可以帮您做很多事情：

**数据查询**
- "今天新增了多少会员" / "会员总数多少"
- "今日营收多少" / "本月营收"
- "余额最多的会员是谁" / "最近注册的会员"
- "张三余额多少" / "查询李四会员信息"

**会员操作**
- "给张三充值100元" / "为李四充值200"
- "给张三扣费30元" / "扣李四50块"
- "新增会员王五 13800138000"
- "删除会员赵六"
- "修改会员张三"

**页面导航**
- "打开会员管理" / "去设备中心"
- "去策略配置" / "打开数据看板"
- "去个人中心" / "回工作台"

**系统操作**
- "切换主题为星河紫境" / "换一个主题"
- "现在几点了" / "今天几号"
- "计算 100 * 25"

**闲聊互动**
- "讲个笑话" / "我好累"
- "谢谢" / "再见"

如果您的问题我没有理解，我会如实告知，不会胡说。请问有什么可以帮您的？`
}

/* ===================== 上下文检测 ===================== */

/**
 * 清洗上下文输入文本：去除空格、全角数字转半角、去除末尾标点
 */
function normalizeContextInput(text: string): string {
  return text
    .replace(/[\uFF10-\uFF19]/g, ch => String.fromCharCode(ch.charCodeAt(0) - 0xFEE0)) // 全角数字转半角
    .replace(/\s+/g, '') // 去除所有空格
    .replace(/[。，！？.,!?;；:：、~～]+$/, '') // 去除末尾标点
}

function isContextReply(text: string): boolean {
  const trimmed = text.trim()
  const cleaned = normalizeContextInput(trimmed)
  return /^(第[一二三四五六七八九十1234567890]个|[一二三四五六七八九十1234567890]|第\d+个|第一个|第二个|第三个|第四个|第五个|好的|确定|确认|是的|没错|可以|行|要|可以啊|行啊|好吧|嗯|哦|啊|不要|取消|算了|否|不|不用|不了|退出|返回|回去|上一个|上一个选项|上一个功能|上一个页面|上一个操作)$/.test(cleaned)
}

function parseContextSelection(text: string): { type: 'select' | 'confirm' | 'cancel'; value?: number; raw: string } {
  const raw = text.trim()
  const normalized = normalizeContextInput(raw)

  // 选择序号
  const selectMatch = normalized.match(/^第([一二三四五六七八九十1234567890])个$/)
  if (selectMatch) {
    const map: Record<string, number> = { '一': 1, '二': 2, '三': 3, '四': 4, '五': 5, '六': 6, '七': 7, '八': 8, '九': 9, '十': 10 }
    const num = map[selectMatch[1]] || parseInt(selectMatch[1], 10)
    return { type: 'select', value: num, raw }
  }
  const numMatch = normalized.match(/^第(\d+)个$/)
  if (numMatch) return { type: 'select', value: parseInt(numMatch[1], 10), raw }

  // 纯数字序号（如 "1", "2"）
  const simpleNumMatch = normalized.match(/^([1-9]\d*)$/)
  if (simpleNumMatch) return { type: 'select', value: parseInt(simpleNumMatch[1], 10), raw }

  // 确认
  if (/^(好的|确定|确认|是的|没错|可以|行|要|可以啊|行啊|好吧|嗯)$/.test(normalized)) {
    return { type: 'confirm', raw }
  }

  // 取消
  if (/^(不要|取消|算了|否|不|不用|不了|退出|返回|回去)$/.test(normalized)) {
    return { type: 'cancel', raw }
  }

  return { type: 'confirm', raw }
}

function handleContextReply(input: string): AssistantReply | null {
  const ctx = context.value
  if (!ctx.lastIntent) return null

  const action = parseContextSelection(input)

  // 主题切换上下文
  if (ctx.lastIntent === 'CHANGE_THEME' && ctx.lastOptions) {
    if (action.type === 'cancel') {
      context.value = { ...ctx, lastIntent: null, lastOptions: null, awaitingConfirm: false }
      return { content: '好的，已取消主题切换。', functionType: 'CONTEXT_CANCEL' }
    }
    if (action.type === 'select' && action.value && action.value <= (ctx.lastOptionValues?.length || 0)) {
      const themeKey = ctx.lastOptionValues![action.value - 1]
      const themeName = themeList.find(t => t.key === themeKey)?.name || themeKey
      context.value = { ...ctx, lastIntent: null, lastOptions: null, awaitingConfirm: false }
      return {
        content: `已为您切换到「${themeName}」主题，视觉效果已更新。`,
        functionType: 'CHANGE_THEME',
        extraData: { theme: themeKey }
      }
    }
    // 未选择具体项，继续等待
    return {
      content: `请从以下主题中选择一个，或说"取消"退出：\n${ctx.lastOptions.map((o, i) => `${i + 1}. ${o}`).join('\n')}`,
      functionType: 'CONTEXT_SELECT',
      suggestions: ctx.lastOptions.slice(0, 4)
    }
  }

  // 导航确认上下文
  if (ctx.lastIntent.startsWith('NAVIGATE_') && ctx.awaitingConfirm) {
    if (action.type === 'confirm') {
      const navType = ctx.confirmAction || ctx.lastIntent
      context.value = { ...ctx, lastIntent: null, awaitingConfirm: false, confirmAction: null }
      return {
        content: '好的，正在跳转...',
        functionType: navType as FunctionType
      }
    }
    if (action.type === 'cancel') {
      context.value = { ...ctx, lastIntent: null, awaitingConfirm: false, confirmAction: null }
      return { content: '已取消跳转。', functionType: 'CONTEXT_CANCEL' }
    }
  }

  // 通用确认
  if (ctx.awaitingConfirm && ctx.confirmAction) {
    if (action.type === 'confirm') {
      const act = ctx.confirmAction
      context.value = { ...ctx, lastIntent: null, awaitingConfirm: false, confirmAction: null }
      return { content: '好的，已确认执行。', functionType: act }
    }
    if (action.type === 'cancel') {
      context.value = { ...ctx, lastIntent: null, awaitingConfirm: false, confirmAction: null }
      return { content: '已取消操作。', functionType: 'CONTEXT_CANCEL' }
    }
  }

  return null
}

/* ===================== 主题切换处理 ===================== */

function handleThemeChange(input: string): AssistantReply | null {
  const themeMatch = detectTheme(input)

  if (themeMatch) {
    const themeName = themeList.find(t => t.key === themeMatch)?.name || themeMatch
    context.value.lastIntent = null
    context.value.lastOptions = null
    return {
      content: `已为您切换到「${themeName}」主题，视觉效果已更新。`,
      functionType: 'CHANGE_THEME',
      extraData: { theme: themeMatch }
    }
  }

  if (/(换|切换|改|更改|设置|调).*?(主题|皮肤|风格|颜色|色调)/.test(input) ||
      /主题.*?(换|切换|改)/.test(input)) {
    const options = themeList.map(t => `${t.name}（${t.desc}）`)
    const optionValues = themeList.map(t => t.key)
    context.value.lastIntent = 'CHANGE_THEME'
    context.value.lastOptions = themeList.map(t => t.name)
    context.value.lastOptionValues = optionValues
    return {
      content: `我可以帮您切换主题，请从以下主题中选择：\n${options.map((o, i) => `${i + 1}. ${o}`).join('\n')}\n\n您可以直接说主题名称，或说"第一个"、"第二个"等。`,
      functionType: 'CHANGE_THEME',
      suggestions: themeList.map(t => t.name).slice(0, 4)
    }
  }

  return null
}

/* ===================== 主处理函数 ===================== */

export function useChatAssistant() {
  const isProcessing = ref(false)

  async function processMessage(input: string): Promise<AssistantReply> {
    isProcessing.value = true
    const trimmed = input.trim()

    try {
      // 1. 空输入
      if (!trimmed) {
        return {
          content: '您似乎什么都没说，请问有什么可以帮您的？',
          functionType: 'UNKNOWN',
          suggestions: ['帮助', '今天新增了多少会员', '切换主题']
        }
      }

      // 2. 会员操作上下文处理（优先级最高，追问金额/手机号等）
      if (context.value.lastData?.memberAction) {
        const ma = context.value.lastData.memberAction as any
        // 用户输入了其他意图词，退出会员操作上下文
        if (/(帮助|help|查询|列表|切换|打开|去|导航|时间|日期|天气|笑话)/.test(trimmed)) {
          context.value.lastData = null
        } else {
          // 检查取消
          if (/^(不要|取消|算了|否|不|不用|不了|退出)$/.test(trimmed)) {
            context.value.lastData = null
            isProcessing.value = false
            return { content: '已取消操作。', functionType: 'CONTEXT_CANCEL' }
          }
          // 解析金额
          const amountMatch = trimmed.match(/^(\d+(?:\.\d+)?)\s*(?:元|块)?$/)
          if (ma.step === 'amount' && amountMatch) {
            const amt = parseFloat(amountMatch[1])
            context.value.lastData = null
            isProcessing.value = false
            const actionMap: Record<string, FunctionType> = {
              recharge: 'MEMBER_RECHARGE',
              consume: 'MEMBER_CONSUME'
            }
            const actionText = ma.action === 'recharge' ? '充值' : '扣费'
            return {
              content: `正在为会员「${ma.memberName}」${actionText} **${amt}元**...`,
              functionType: actionMap[ma.action] || 'UNKNOWN',
              extraData: { memberName: ma.memberName, amount: amt, fromContext: true }
            }
          }
          // 解析手机号
          const phoneMatch = trimmed.match(/^(1[3-9]\d{9})$/)
          if (ma.step === 'phone' && phoneMatch) {
            const phone = phoneMatch[1]
            context.value.lastData = null
            isProcessing.value = false
            return {
              content: `正在新增会员「${ma.memberName}」，手机号 **${phone}**...`,
              functionType: 'MEMBER_CREATE',
              extraData: { memberName: ma.memberName, phone, fromContext: true }
            }
          }
          // 无法解析，继续追问
          isProcessing.value = false
          const fieldText = ma.step === 'amount' ? '金额（如：100元）' : '手机号（如：13800138000）'
          return {
            content: `请输入有效的${fieldText}。`,
            functionType: 'CONTEXT_SELECT',
            suggestions: ma.step === 'amount' ? ['50元', '100元', '200元', '500元'] : ['13800138000']
          }
        }
      }

      // 3. 上下文回复处理
      if (isContextReply(trimmed)) {
        const ctxReply = handleContextReply(trimmed)
        if (ctxReply) {
          isProcessing.value = false
          return ctxReply
        }
      }

      // 4. 主题切换特殊处理
      const themeReply = handleThemeChange(trimmed)
      if (themeReply) {
        isProcessing.value = false
        return themeReply
      }

      // 5. 会员操作意图解析（充值、扣费、新增、删除等）
      const memberAction = parseMemberAction(trimmed)
      if (memberAction) {
        isProcessing.value = false
        const { action, memberName, amount, phone, hasMissing, missingFields } = memberAction
        if (hasMissing) {
          context.value.lastData = {
            memberAction: {
              action,
              memberName,
              step: missingFields[0],
              ...(phone ? { phone } : {})
            }
          }
          const fieldText = missingFields[0] === 'amount' ? '金额' : missingFields[0] === 'phone' ? '手机号' : '信息'
          return {
            content: `请告诉我${fieldText}是多少？`,
            functionType: 'CONTEXT_SELECT',
            suggestions: missingFields[0] === 'amount' ? ['50元', '100元', '200元', '500元'] : missingFields[0] === 'phone' ? ['13800138000'] : []
          }
        }
        const actionMap: Record<string, FunctionType> = {
          recharge: 'MEMBER_RECHARGE',
          consume: 'MEMBER_CONSUME',
          create: 'MEMBER_CREATE',
          update: 'MEMBER_UPDATE',
          delete: 'MEMBER_DELETE',
          query_balance: 'QUERY_MEMBER_BALANCE',
          query_detail: 'QUERY_MEMBER_DETAIL'
        }
        const actionTextMap: Record<string, string> = {
          recharge: '充值',
          consume: '扣费',
          create: '新增',
          update: '修改',
          delete: '删除',
          query_balance: '查询余额',
          query_detail: '查询详情'
        }
        const ft = actionMap[action]
        const text = actionTextMap[action]
        if (action === 'recharge' || action === 'consume') {
          return {
            content: `正在为会员「${memberName}」${text} **${amount}元**...`,
            functionType: ft,
            extraData: { memberName, amount }
          }
        }
        if (action === 'create') {
          return {
            content: `正在新增会员「${memberName}」，手机号 **${phone}**...`,
            functionType: ft,
            extraData: { memberName, phone }
          }
        }
        if (action === 'delete') {
          return {
            content: `正在删除会员「${memberName}」...`,
            functionType: ft,
            extraData: { memberName }
          }
        }
        return {
          content: `正在${text}...`,
          functionType: ft,
          extraData: { memberName, amount, phone }
        }
      }

      // 6. 意图匹配（按优先级排序）
      const sortedIntents = [...knownIntents].sort((a, b) => (b.priority || 0) - (a.priority || 0))
      for (const intent of sortedIntents) {
        for (const pattern of intent.patterns) {
          const match = trimmed.match(pattern)
          if (match) {
            isProcessing.value = false
            const resp = typeof intent.response === 'function'
              ? intent.response(match, trimmed)
              : intent.response

            // 导航类意图记录上下文，方便用户确认
            if (intent.type.startsWith('NAVIGATE_')) {
              context.value.lastIntent = intent.type
              context.value.awaitingConfirm = true
              context.value.confirmAction = intent.type
            } else {
              context.value.lastIntent = intent.type
              context.value.awaitingConfirm = false
              context.value.confirmAction = null
            }

            return {
              content: resp,
              functionType: intent.type
            }
          }
        }
      }

      // 5. 未知意图 - 尝试模糊匹配
      const fuzzyReply = tryFuzzyMatch(trimmed)
      if (fuzzyReply) {
        isProcessing.value = false
        return fuzzyReply
      }

      // 6. 完全未知
      isProcessing.value = false
      return {
        content: '抱歉，我还没学会这个技能，暂时无法回答您的问题。您可以输入"帮助"查看我能做什么，或者换个方式描述您的需求。',
        functionType: 'UNKNOWN',
        suggestions: ['帮助', '今天新增了多少会员', '切换主题', '现在几点']
      }
    } finally {
      isProcessing.value = false
    }
  }

  function getWelcomeMessage(): string {
    return getWelcomeMessageImpl()
  }

  return {
    isProcessing,
    processMessage,
    getWelcomeMessage
  }
}

/* ===================== 会员操作参数解析 ===================== */

function parseMemberAction(input: string): {
  action: 'recharge' | 'consume' | 'create' | 'update' | 'delete' | 'query_balance' | 'query_detail'
  memberName?: string
  amount?: number
  phone?: string
  hasMissing: boolean
  missingFields: string[]
} | null {
  const text = input.trim()

  // 充值：给张三充值100元 / 为李四充值200 / 王五充100块
  const rechargeWithAmount = text.match(/(?:给|帮|为|替)?\s*([\u4e00-\u9fa5]{1,6})\s*(?:会员)?\s*充(?:值|钱)?\s*(\d+(?:\.\d+)?)\s*(?:元|块)?/)
  if (rechargeWithAmount) {
    return { action: 'recharge', memberName: rechargeWithAmount[1], amount: parseFloat(rechargeWithAmount[2]), hasMissing: false, missingFields: [] }
  }
  const rechargeNoAmount = text.match(/(?:给|帮|为|替)?\s*([\u4e00-\u9fa5]{1,6})\s*(?:会员)?\s*充(?:值|钱)?$/)
  if (rechargeNoAmount && !text.includes('多少')) {
    return { action: 'recharge', memberName: rechargeNoAmount[1], hasMissing: true, missingFields: ['amount'] }
  }

  // 扣费/消费：给张三扣30元 / 扣李四100块 / 张三消费50元
  const consumeWithAmount = text.match(/(?:给|帮|为|替)?\s*([\u4e00-\u9fa5]{1,6})\s*(?:会员)?\s*(?:消费|扣(?:费|款|钱)?)\s*(\d+(?:\.\d+)?)\s*(?:元|块)?/)
  if (consumeWithAmount) {
    return { action: 'consume', memberName: consumeWithAmount[1], amount: parseFloat(consumeWithAmount[2]), hasMissing: false, missingFields: [] }
  }
  const consumeNoAmount = text.match(/(?:给|帮|为|替)?\s*([\u4e00-\u9fa5]{1,6})\s*(?:会员)?\s*(?:消费|扣(?:费|款|钱)?)$/)
  if (consumeNoAmount && !text.includes('多少')) {
    return { action: 'consume', memberName: consumeNoAmount[1], hasMissing: true, missingFields: ['amount'] }
  }

  // 新增会员：新增会员王五 13800138000 / 添加会员赵六
  const createWithPhone = text.match(/(?:新增|添加|创建|办|开)\s*(?:会员|客户)?\s*([\u4e00-\u9fa5]{1,6})(?:\s+|\s*，\s*)(1[3-9]\d{9})/)
  if (createWithPhone) {
    return { action: 'create', memberName: createWithPhone[1], phone: createWithPhone[2], hasMissing: false, missingFields: [] }
  }
  const createNoPhone = text.match(/(?:新增|添加|创建|办|开)\s*(?:会员|客户)?\s*([\u4e00-\u9fa5]{1,6})/)
  if (createNoPhone) {
    return { action: 'create', memberName: createNoPhone[1], hasMissing: true, missingFields: ['phone'] }
  }

  // 删除会员
  const deleteMatch = text.match(/(?:删除|移除|删掉|取消)\s*(?:会员|客户)?\s*([\u4e00-\u9fa5]{1,6})/)
  if (deleteMatch) {
    return { action: 'delete', memberName: deleteMatch[1], hasMissing: false, missingFields: [] }
  }

  // 修改会员
  const updateMatch = text.match(/(?:修改|更新|改|编辑)\s*(?:会员|客户)?\s*([\u4e00-\u9fa5]{1,6})/)
  if (updateMatch) {
    return { action: 'update', memberName: updateMatch[1], hasMissing: false, missingFields: [] }
  }

  // 查询余额：张三余额多少 / 查李四余额
  const balanceMatch = text.match(/([\u4e00-\u9fa5]{1,6})\s*(?:会员)?.*?(?:余额|还有多少钱|剩多少|剩余多少|账户里)/)
  if (balanceMatch && !text.includes('充值') && !text.includes('扣费') && !text.includes('消费')) {
    return { action: 'query_balance', memberName: balanceMatch[1], hasMissing: false, missingFields: [] }
  }

  // 查询详情：查张三会员信息 / 查询李四详情
  const detailMatch = text.match(/(?:查(?:询|一下)?|看|找)\s*(?:会员|客户)?\s*([\u4e00-\u9fa5]{1,6})/)
  if (detailMatch && !text.includes('余额') && !text.includes('充值') && !text.includes('扣费')) {
    return { action: 'query_detail', memberName: detailMatch[1], hasMissing: false, missingFields: [] }
  }

  return null
}

/* ===================== 模糊匹配 ===================== */

function tryFuzzyMatch(input: string): AssistantReply | null {
  const text = input.toLowerCase()

  // 包含关键词的粗略匹配
  if (/(会员|客户|顾客|vip)/.test(text) && /(多少|数量|统计|总数)/.test(text)) {
    return {
      content: '您似乎在询问会员相关数据，我猜测您可能想了解会员总数。正在为您查询...',
      functionType: 'QUERY_MEMBER_COUNT',
      suggestions: ['今天新增了多少会员', '查看会员列表']
    }
  }

  if (/(钱|收入|营收|营业额|业绩|赚|挣)/.test(text) && /(多少|统计)/.test(text)) {
    return {
      content: '您似乎在询问营收数据，正在为您查询今日营收...',
      functionType: 'QUERY_TODAY_REVENUE'
    }
  }

  if (/(主题|皮肤|颜色|风格|色调|界面)/.test(text)) {
    return {
      content: '您想切换主题吗？请告诉我您想要哪个主题，比如"星河紫境"、"樱花幻境"等。',
      functionType: 'CHANGE_THEME',
      suggestions: ['北欧冰川', '星河紫境', '樱花幻境', '极光森林']
    }
  }

  if (/(去|打开|进入|跳转|到).*?(页|模块|功能)/.test(text) || /(导航|跳转|打开).*?(去|到)/.test(text)) {
    return {
      content: '您想前往哪个页面？我可以帮您跳转至会员管理、设备中心、策略配置、数据看板、个人中心等模块。',
      functionType: 'HELP',
      suggestions: ['打开会员管理', '去数据看板', '去策略配置']
    }
  }

  return null
}

function getWelcomeMessageImpl(): string {
  return getGreeting()
}
