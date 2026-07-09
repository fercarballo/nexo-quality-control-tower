# Definición de Listo (Definition of Ready)

- [ ] El **requisito de negocio** está escrito y es verificable.
- [ ] Tiene una **clave** (id) que coincide con la de Jira.
- [ ] Se sabe **qué prueba (o pruebas)** lo verificarán, y su nombre permite un patrón inequívoco.
- [ ] Si aún no hay prueba, se acepta explícitamente que el **gate estará en rojo** hasta que la haya.
- [ ] Si toca la integración con Xray, se sabe qué campo del payload cambia y cómo se verificará
      **sin credenciales**.

Un requisito nuevo en `requirements.csv` **sin prueba** es una decisión consciente: hace fallar el
pipeline hasta que alguien lo cubra. Eso es intencional.
