const { defineConfig } = require("cypress");

module.exports = defineConfig({
  e2e: {
    setupNodeEvents(on, config) {
      // implement node event listeners here
    },
  },
});

module.exports = defineConfig({
  e2e: {
    baseUrl: 'http://localhost:3000', // Gebruik jouw URL
    specPattern: 'cypress/e2e/**/*.cy.js', // Locatie van je testbestanden
    supportFile: false, // Optioneel: uitschakelen van extra Cypress ondersteuning
  },
});