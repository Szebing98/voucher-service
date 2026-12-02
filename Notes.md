- What has changed
  Added Pessimistic Write Lock to avoid race condition
  Added transaction to allow rollback when the data is failed to write into database

- haven't change
  API Key can be written in application.properties
  The existing campaign statistics logic remains unchanged to preserve the current API behavior and avoid unrelated changes.

- What you'd do next if you had another day
-  Replace a potential N+1 query issue in CampaignStatsService, where redemption records are queried individually for each voucher. 

- What did you get wrong first, and how did you notice?
  I realized that I had selected an invalid Gradle version without verifying its availability first. Checking gradle-wrapper.properties

- Which AI suggestion did you reject, and why?


- What took you longest?
  Understanding Java + SpringBoot
  Setting up Java

AI Conversation Log
   https://chatgpt.com/c/6b0f17e6-c798-83ec-92eb-ce4e2a7d494b

