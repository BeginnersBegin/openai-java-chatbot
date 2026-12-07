::page{title="Creating a Chatbot Using OpenAI and Java"}

<img src="https://cf-courses-data.s3.us.cloud-object-storage.appdomain.cloud/cc201/images/IDSN-logo.png" width="250" alt="cognitiveclass.ai logo">
<br>
<br>

**Estimated time:** 20 minutes

## Learning objectives
After completing this lab, you will be able to:

- Implement a basic chatbot using OpenAI's API integrated with Java.
- Test and refine chatbot responses to ensure accurate, context-aware answers to software development queries.

## Overview

Familiarizing yourself with the process of developing a basic chatbot helps you respond to software development–related questions. In this lab, you'll explore how to use OpenAI's API along with Java to build this interactive chatbot. Let's get started!

To perform the exercises given in this lab, you'll use the Cloud IDE lab environment. This is where all of your development will take place.

## About Cloud IDE lab

Your IBM Cloud IDE environment is a temporary environment and does not store your work after you close the lab environment. It is highly recommended that you push all changes made to your own GitHub repository so that you can recreate your work in a new lab environment at a later time. As you attempt the labs, your experience and output might be different than what is seen here.

Also, this environment is shared. It is recommended not to store any personal information, usernames, passwords, or access tokens in this environment for any purpose.

> **Note:**
> 1. If you haven't generated a **GitHub Personal Access Token**, you should do so now. You will need it to push code back to your repository. It should have `repo` and `write` permissions and be set to expire in `60` days. When Git prompts you for a password in the Cloud IDE environment, use your Personal Access Token instead.
> 2. The environment may be recreated at any time so you may find that you have to perform the **Initialize Development Environment** step each time the environment is created.
> 3. In the next step, clone the GitHub repository that contains the starter code for this lab.

If you need familiarity with the IBM generative AI lab environment, explore the [Hands-on-Lab: Get familiar with GenAI Classroom](https://cf-courses-data.s3.us.cloud-object-storage.appdomain.cloud/IBMSkillsNetwork-AI0274EN-SkillsNetwork/labs/Module1/Get_familiar_with_GenAI_Classroom.md.html) for reference.

**Notes:**

- The prompts used in this lab are provided for reference only. You can create your own prompts and generate responses using generative AI. You might receive different responses even if you use the same prompt from this lab.

- If the model specified in this lab is deprecated, please select a non-deprecated generative AI model for your task.

::page{title="Exercise 1: Verifying the environment and command-line tools"}

Step 1: Open a terminal window using the menu in the editor: `Terminal > New Terminal`.

> **Note:** If the terminal is already open, skip this step.

<img src="https://cf-courses-data.s3.us.cloud-object-storage.appdomain.cloud/IBMSkillsNetwork-CC0200EN-Coursera/images/env&cmdlinetools_1.png" width="880" height="475" alt="Open new terminal"><br>

Step 2: The terminal appears as shown below.

<img src="https://cf-courses-data.s3.us.cloud-object-storage.appdomain.cloud/wcgzCXLXlUkI5lp0pGOqZw/1-terminal.png" width="1026" height="150">

::page{title="Exercise 2: Creating an application"}

Step 1: Open a terminal window using the menu in the editor: **Terminal > New Terminal**.

![Terminal window shows terminal menu with New Terminal highlighted](https://cf-courses-data.s3.us.cloud-object-storage.appdomain.cloud/IBMSkillsNetwork-CC0200EN-Coursera/images/new_terminal.png "new terminal")

If you are not currently in the project folder, run:

```bash
cd /home/project
```

Step 2: Run the following command to clone the Git repository that contains the starter code needed for this project.

If the `openaijavalab` folder already exists in `/home/project`, skip this step.

```bash
git clone https://github.com/ibm-developer-skills-network/cyigb-Create-a-Chatbot-using-OpenAI-and-Java openaijavalab
```

> **Note:** If you created incorrect duplicate files during an earlier attempt, delete the mistakenly created `src/main/java/com/chatbot/resources` folder before continuing.

Step 3: Change to the directory to start working on the lab.

```bash
cd openaijavalab
```

Step 4: List the content of this directory to see the artifacts for this lab.

```bash
ls
```

::page{title="Exercise 3: Building the application"}

Step 1: Click the **Terminal** menu and select **New Terminal**.

![Terminal window shows terminal menu with New Terminal highlighted](https://cf-courses-data.s3.us.cloud-object-storage.appdomain.cloud/IBMSkillsNetwork-CC0200EN-Coursera/images/new_terminal.png "new terminal")

If you are not currently in the project folder, run:

```bash
cd /home/project/openaijavalab
```

Step 2: Run the Maven install command.

```bash
mvn clean install
```

::page{title="Exercise 3.1: Understanding the project and front end"}

#### index.html

::openFile{path="/home/project/openaijavalab/src/main/resources/static/index.html"}

- Displays the main webpage users see when they visit the chatbot
- Contains the structure of the chat interface including the header, chat window, and input box
- Links to CSS for styling and JavaScript for functionality
- Triggers the `sendMessage()` function from `main.js` when users click **Send**

#### style.css

::openFile{path="/home/project/openaijavalab/src/main/resources/static/style.css"}

- Defines the visual styling of the chatbot interface
- Creates the header, message bubbles, and input box styles
- Makes the chat window scrollable and controls layout sizing
- Defines hover styling for the send button

#### main.js

::openFile{path="/home/project/openaijavalab/src/main/resources/static/main.js"}

- Runs in the user's browser
- Handles sending messages and displaying responses
- Updates the chat window with user and chatbot messages
- Communicates with the server to retrieve responses

::page{title="Exercise 3.2: Understanding the server and chatbot functionality"}

#### ChatbotApplication.java

::openFile{path="/home/project/openaijavalab/src/main/java/com/chatbot/ChatbotApplication.java"}

- Entry point of the Java application
- Uses the `@SpringBootApplication` annotation to configure Spring Boot
- Launches the embedded web server when the application runs

#### ChatbotController.java

::openFile{path="/home/project/openaijavalab/src/main/java/com/chatbot/controller/ChatbotController.java"}

- Handles HTTP requests from the browser
- Maps `/getChatbotResponse` requests to the controller method
- Receives user messages as JSON and sends them to the OpenAI service
- Returns the chatbot response back to the browser

#### application.properties

::openFile{path="/home/project/openaijavalab/src/main/resources/application.properties"}

- Sets the server port to 3000
- Reads the API key from the `OPENAI_API_KEY` environment variable
- Configures static file locations

#### pom.xml

::openFile{path="/home/project/openaijavalab/pom.xml"}

- Defines project dependencies and configuration
- Includes Spring Boot Web and other required libraries
- Downloads dependencies during the build process

::page{title="Exercise 3.3: Understanding the OpenAI API module"}

#### OpenAIService.java

::openFile{path="/home/project/openaijavalab/src/main/java/com/chatbot/service/OpenAIService.java"}

- Connects to OpenAI's API using Spring's `RestTemplate`
- Sends requests with user messages and API configuration
- Parses the JSON response returned from OpenAI
- Handles exceptions and returns readable error messages

::page{title="Exercise 4: Run your application"}

Follow the steps below to run the application:

Before you run the application, make sure the `OPENAI_API_KEY` environment variable is available in your lab environment.

Step 1: Execute the following commands in the **Terminal**. If you already ran `mvn clean install` and did not change any project files, you can skip that command and run `mvn spring-boot:run` only.

```bash
cd /home/project/openaijavalab
mvn clean install
mvn spring-boot:run
```

Wait until the terminal shows that the server has started successfully, and then continue.

Step 2: Select the **Skills Network** icon in the left panel to open the **Skills Network Toolbox**.

<img src="https://cf-courses-data.s3.us.cloud-object-storage.appdomain.cloud/bCNYqCzC5Z5dgduZN21MRg/2-launchliveserver.png" width="271" height="525">

Step 3: Select **Launch Application**.

Step 4: Enter **3000** in the **Application Port** field, then click **Your Application** to launch the server.

<img src="https://cf-courses-data.s3.us.cloud-object-storage.appdomain.cloud/4i8xAn_5zrnlzbGUQzc9MA/portno.png" width="854" height="330">

Step 5: The resulting screen should display a chat window similar to the following.

<img src="https://cf-courses-data.s3.us.cloud-object-storage.appdomain.cloud/ixyZwm9hm5JkfjM4R_D3Gw/chat1.png" width="685" height="400">

::page{title="Exercise 5: Test your application"}

Prompt the following software development–related questions one at a time by entering them in the **Ask me anything** text box.

Click **Send** to receive a response from the chatbot.

| Sample question 1: What is Agile methodology? |
| ------------ |
| Sample output: <img src="https://cf-courses-data.s3.us.cloud-object-storage.appdomain.cloud/ITDGPxuIF9ux0s4w9XyCRw/chat2.png" width="676" height="360"> |

| Sample question 2: What is the difference between a stack and a queue? |
| ------------ |
| Sample output: <img src="https://cf-courses-data.s3.us.cloud-object-storage.appdomain.cloud/9px-ELMbinifNea3PZ_cxg/chat3.png" width="657" height="355"> |

::page{title="Summary"}

Congratulations!

You have successfully completed the **Creating a Chatbot Using OpenAI and Java** lab. In this lab, you created a basic chatbot with OpenAI and Java that responds to software development questions. The exercises used the Skills Network–provided OpenAI APIs.

## Author(s)

- [Ramanujam Srinivasan](https://www.linkedin.com/in/ramanujamrs/)

<p align="center">© IBM Corporation. All rights reserved.</p>
<!--
## Changelog
| Date | Version | Changed by | Change Description |
|------|--------|-----------|-------------------|
| 2025-10-02 | 0.1 | Ramanujam Srinivasan | Initial version created |
| 2025-10-14 | 0.2 | Gajalalshmi Chittibabu | ID review and updates |
| 2025-10-14 | 0.3 | Praveen Thapliyal | QA review |
| 2026-02-23 | 0.4 | P. Kravitz | Post UXQA edit for the Getting Started with Cloud IDE lab. Edits to reduce image distortion. |
| 2026-03-06 | 0.4 | P. Kravitz | Reverted to prior version for correction review. |
| 2026-03-06 | 0.5 | P. Kravitz | Applied safe editorial fixes: improved overview grammar, clarified Cloud IDE environment sentence, standardized "Estimated time:" formatting, added punctuation to instructional steps, simplified several descriptive sentences. No structural, command, image, or workflow changes made. |
| 2026-03-09 | 0.6 | P. Kravitz | Fixed ::openFile path issues, clarified the repo clone and rerun workflow, added API key and run-step guidance, and kept the existing screenshots unchanged.|
-->

