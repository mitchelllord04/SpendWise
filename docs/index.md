---
title: SpendWise
---
<link rel="stylesheet" href="style.css?v=2">

# Spendwise 

Spendwise is a mobile app that helps the management of personal finances and savings. The app is designed to let users take control of their spending in order to build better spending/saving habits. 
- This app allows users to view their expenses via charts that update in real time, log their expenses by category and connect those expenses to personalized budgets.
- Saving Circles can be created where groups can share and collaborate on saving challenges. 
- Integrated into this app is an AI chatbot that is trained specifically on giving financial tips. 
- The app sends notifications about deadlines as well as when expenses are reaching their budget amount, in order to further keep the user's engaged and aware of their finances.

---

# Design and Architecture

### Model-view-viewmodel (MVVM) Architecture Pattern
This app was built using the Model-view-viewmodel (MVVM) architecture. This was done in order to ensure there was a clear seperation between the UI, business logic, and data. 
- Model: This model holds all data logic and no ui logic. Within this model are classes such as expense, Budget, as well as firestoreHelper. 
- View: The view model contains classes that display data from the Viewmodel classes. Classes within this model include: dashboardActivity, and BudgetActivity. 
- ViewModel: the viewModel exposes the business logic to the UI, connecting the UI with the data. Classes within this model include: ChatBotViewModel, and LoginViewModel. 

### FirestoreHelper Singleton
A single class is responsible for all Firestore database operations. 
- This centralizes all firebase calls so the rest of the classes within this app do not need directly call Firebase. 

### SOLID Principles
All SOLID principles were implemented gracefully throughout this project. 
- This was done in order to make the code more understandable, maintainable, as well as expandable.
- Examples of SOLID principles used within this project are: Single Responsibility Principle, seen within the FirestoreHelper class, as well as the Open/Closed principle, used within the ChartStrategy and chartFactory class.

### Diagram
The sequence diagram is provided to show how each of the objects implemented within our project interact with each other in order to fully contribute to the user's experience and aid in the mission of building better financial habits. 

<img src="assets/projSD.png" width="700">

---

### User Interface (UI)
Throughout this project, we wanted to be as minimal as possible while still showing the most relevant data necessary for the user. Clear quick navigation and consistency was a clear goal throughout this development. 
- To achieve this, patterns were repeatedly used when dealing with charts and cards to make them consistent. Buttons throughout the app behave the same, and the color themes are unified.

### Dashboard
<img src="assets/dashboard.png" width="300">

### Expense
<img src="assets/expense.png" width="300">

### Budget
<img src="assets/budget.png" width="300">

### Saving Circle
<img src="assets/saving.png" width="300">

### ChatBot
<img src="assets/chatbot.png" width="300">


---

### Functionality
https://youtu.be/FquzSbX8UIk?si=QFICmiEL0v6B1jOe

---

### Conclusion 
The development of SpendWise throughout the semester allowed our team to develop hands on experience dealing with UI/UX princples, design patterns, database integration, as well as application design. Additionally, the development of this app showed us how important collaborating and communicating with each is in order to develop a product we are all individually proud of at the end of it. 

Each team member was given tasks to do at the beginning of each sprint, which there were a total of 4. This means that each team member equally contributed to the development of the app, ranging from the development and display of the dashboard activities, to the expense and budget logging and tracking, to the UI navigation. In order to do this in an orderly manner, we communicated extensively and did not hesisate to ask or inquire about a topic that could be confusing for any one of us. 

Though, we did face many challenging tasks. The implementations, such as implementing the saving circles as well as displaying the real time data analytics and making sure it would be updated accordingly were very difficult and we spent many hours debugging code dealing with that. Outside of the actual implementation, we are down a member, as we were originally a group of 6, meaning that the load for each member increased, further adding onto the amount of difficult tasks we had to individually implement. 

---

### Contributors 

| Name | Contribution |
|------|--------------|
| Jason | Kickstarting deployment, spendwise summary |
| Mitchell | Design and architecture write-up |
| Grace | Diagram and UI |
| Vikram | Conclusion, UI Consistency |
| Adi | UI consistency, pictures|
