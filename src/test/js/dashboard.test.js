const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const vm = require("node:vm");
const path = require("node:path");
const read = file => fs.readFileSync(path.join(__dirname, "../../main/webapp", file), "utf8");

test("Refresh replaces every dashboard count, including zero", async () => {
    const cards = Array.from(read("dashboard.jsp").matchAll(/data-stat="(\w+)"/g),
        match => ({dataset: {stat: match[1]}, textContent: "99"}));
    const context = vm.createContext({
        document: {
            querySelector: () => ({value: ""}),
            querySelectorAll: selector => selector === "[data-stat]" ? cards : [],
            getElementById: id => id === "operations" ? null : {replaceChildren(){}, options:[{}]}
        },
        window: {addEventListener() {}},
        setInterval() {},
        fetch: async () => ({ok:true, json:async () => []})
    });
    vm.runInContext(read("operations.js"), context);
    await vm.runInContext(`
        api = async () => ({
            stats: {totalUsers:7, failedLogins:0, openIncidents:3, blockedAccounts:1},
            incidents: [], risks: [], sources: []
        });
        message = recentIncidents = table = timeline = traffic = () => {};
        refresh()
    `, context);
    assert.deepEqual(cards.map(card => Number(card.textContent)), [7, 0, 3, 1]);
});
