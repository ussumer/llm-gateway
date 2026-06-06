# 前面三章太少了!
## interface/implements
interface/implements可以认为是父类和子类之间的样子,但是准确的来说是:
>这个类实现了这个接口要求的能力。
## @Override
这个的作用是确保子类继承了父类或者实现了接口
## 为什么写`"fast".equals(request.model())`
这个是为了防止`request.model()`是null,导致你要是写`model.equals("fast")`会空指针异常