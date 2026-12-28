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
            getElementById: id => id === "operations" ? null : id === "investigate" ? {elements:{note:{value:""}}} : {replaceChildren(){}, options:[{}]}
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

test("A slow refresh cannot replace newer data or reset an incident draft", async () => {
    const deviceMessage = {textContent:""};
    const context = vm.createContext({
        document: {
            querySelector: () => ({value:""}),
            querySelectorAll: () => [],
            getElementById: id => ({
                deviceMessage,
                caseId: {value:"7", replaceChildren(){}, options:[{}]},
                investigate: {elements:{note:{value:"In progress"}}}
            })[id]
        },
        Option: function(){},
        window: {addEventListener() {}},
        setInterval() {}
    });
    vm.runInContext(read("operations.js"), context);
    await vm.runInContext(`
        let complete, renders=[], resets=0, errors=0;
        const data={incidents:[["7","","","TEST","","OPEN"]],generated:"new"};
        api=()=>new Promise(resolve=>complete=resolve);
        message=msg=>{if(msg.startsWith("Could not")) errors++;};
        recentIncidents=table=()=>{};
        traffic=result=>renders.push(result.generated);
        timeline=()=>resets++;
        const pending=refresh();
        api=async()=>data;
        refresh().then(()=>{complete({...data,generated:"old"});return pending;})
    `,context);
    assert.equal(vm.runInContext("renders.join()",context),"new");
    assert.equal(vm.runInContext("resets+errors",context),0);
    assert.equal(deviceMessage.textContent,"Could not load sessions.");
    await vm.runInContext("api=async()=>[]; devices()",context);
    assert.equal(deviceMessage.textContent,"");
});
